package com.fgol.platform.display;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolImage;
import com.fgol.platform.graphics.primitives.BlendMode;
import com.fgol.platform.graphics.primitives.Line2D;
import com.fgol.platform.graphics.primitives.PODModel;
import com.fgol.platform.graphics.primitives.Sprite;
import com.fgol.platform.graphics.primitives.SpriteEx;
import com.fgol.platform.graphics.primitives.Triangle2D;
import com.fgol.platform.graphics.primitives.Triangle2DVertexColoured;
import com.fgol.platform.system.Host;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Vector;

/*
 * NEW (PLATFORM_ADAPTER). Port of the original GL ES 1.1 renderer (Recovered\...\platform\display\SimpleGLRenderer.java
 * and its subclass BatchGLRenderer.java, which GLGameView uses; truth: smali_1.5.5) onto libGDX GL20 (GL ES 2 / GL 2+).
 * The draw-list walk, batching rules, state caching, texture cache and every vertex / UV computation are the original
 * code; only the GL 1.1 fixed-function calls are replaced by an emulation:
 *   - glColor4f current colour + GL_TEXTURE_ENV_MODE GL_MODULATE  -> uniform u_color, fragment = texel * u_color
 *   - glEnable(GL_TEXTURE_2D) on / off, glColorPointer           -> one shader per glState (textured / flat / per-vertex)
 *   - glDrawTexfOES + GL_TEXTURE_CROP_RECT_OES (drawSprite)     -> a window-space quad whose fragment shader evaluates
 *     the OES_draw_texture formula per fragment from gl_FragCoord: s = (Ucr + (X - Xs) * Wcr / Ws) / Wt,
 *     t = (Vcr + (Y - Ys) * Hcr / Hs) / Ht (X, Y = fragment centre), so no interpolated texcoords are involved
 *   - glOrthof(0, viewWidth, 0, viewHeight, 0, 1) + glVertexPointer -> Matrix4 ortho + a dynamic Mesh (VBO)
 * Unchanged from the original: blending always on, GL_SRC_ALPHA / GL_ONE_MINUS_SRC_ALPHA (0) or GL_SRC_ALPHA / GL_ONE
 * (1); alpha test never enabled (glAlphaFunc is set but GL_ALPHA_TEST is not); dithering and depth test off; texture
 * filtering GL_NEAREST when fgolImage.pointSampling else GL_LINEAR (min and mag, no mipmaps), clamp to edge; raw
 * textures upload level 0 only, as the original (the mip levels in the file are never uploaded), with the file bytes as
 * they are (format GL_RGBA / GL_RGB from fgolImage.alpha, type fgolImage.pixelFormat).
 * Divergences that cannot be avoided are marked "DIVERGENCE" below.
 */
public class GdxRenderer implements fgolImage.UploadListener {
    public static final int cGLStateLine = 2;
    public static final int cGLStateLineVertexColoured = 3;
    public static final int cGLStateSprite = 1;
    public static final int cGLStateSpriteBatch = 4;
    public static final int cGLStateUnknown = 0;
    public static final int cMaxResID = 512;
    public static final long cMaxTextureLoadTime = 1000;
    static final float cOO255 = 0.003921569f;
    private static final int cMaxPolygonsPerDraw = 256;

    private static final int GL_RGBA8_OES = 32856; // compressedFormat of raw (uncompressed) textures
    private static final int GL_COMPRESSED_RGBA_PVRTC_4BPPV1_IMG = 35842;

    // DIVERGENCE (crash only): the original line_pts held cMaxPolygonsPerDraw * 6 floats, so a strip of 512 connected
    // lines (513 vertices) overflowed it (ArrayIndexOutOfBoundsException). Here the arrays are large enough.
    private final float[] line_pts = new float[cMaxPolygonsPerDraw * 9 + 16];
    private final float[] triangle_pts = new float[cMaxPolygonsPerDraw * 9 + 16];
    private final float[] colour_pts = new float[cMaxPolygonsPerDraw * 12 + 16];

    // texture cache, keyed like the original: resourceID & 0xFFFF, 512 slots, -1 = empty
    private final int[] textureCache = new int[cMaxResID];
    private final fgolImage[] textureCacheInfo = new fgolImage[cMaxResID];
    // SimpleGLRenderer.vecImagesToDelete / vecImagesToUpload; filled from any thread, emptied on the GL thread
    private final Vector vecImagesToDelete = new Vector();
    private final Vector vecImagesToUpload = new Vector();
    private final Object queueLock = new Object();

    private Vector vecPending;
    private int viewWidth = 480;
    private int viewHeight = 320;
    private float scaleX = 1.0f;
    private float scaleY = 1.0f;
    private int pixelWidth = 480;
    private int offsetX, offsetY, fullWidth = 480, fullHeight = 320; // fit rectangle in the framebuffer (letterbox)
    private int pixelHeight = 320;
    private boolean loadingTextures = false;
    private long loadStartTime;
    private int glState = 0;
    private int last_texture = -1;
    private int last_colour = 0;
    private int last_blend_mode = -1;

    // emulated GL 1.1 current colour (glColor4f)
    private float curR = 1.0f, curG = 1.0f, curB = 1.0f, curA = 1.0f;

    // GL objects
    private static final int STRIDE = 8; // x, y, u, v, r, g, b, a
    private static final int MAX_VERTS = 2048;
    private final float[] verts = new float[MAX_VERTS * STRIDE];
    private final Mesh mesh;
    private final ShaderProgram texShader;     // glState 4: textured triangles, interpolated UVs
    private final ShaderProgram drawTexShader; // glState 1: glDrawTexfOES emulation
    private final ShaderProgram flatShader;    // glState 2: untextured, current colour
    private final ShaderProgram vcShader;      // glState 3: untextured, colour array
    private final Matrix4 viewProj = new Matrix4();
    private final Matrix4 pixelProj = new Matrix4();
    private ByteBuffer uploadScratch;

    /** Call on the GL thread, after libGDX started. */
    public GdxRenderer() {
        for (int i = 0; i < cMaxResID; i++) {
            textureCache[i] = -1;
            textureCacheInfo[i] = null;
        }
        boolean glsl150 = Gdx.app.getType() == Application.ApplicationType.Desktop && Gdx.gl30 != null;
        String vs = "ATTR vec2 a_position;\n"
                + "ATTR vec2 a_texCoord0;\n"
                + "ATTR vec4 a_color;\n"
                + "uniform mat4 u_proj;\n"
                + "VOUT vec2 v_uv;\n"
                + "VOUT vec4 v_color;\n"
                + "void main() {\n"
                + "  v_uv = a_texCoord0;\n"
                + "  v_color = a_color;\n"
                + "  gl_Position = u_proj * vec4(a_position, 0.0, 1.0);\n"
                + "}\n";
        String fsTex = "uniform sampler2D u_tex;\n"
                + "uniform vec4 u_color;\n"
                + "uniform vec4 u_clampN;\n" // HD mode only: frame rect in normalised s,t (x0, y0, x1, y1), samples clamped to its edge texels; z <= 0 = off
                + "uniform vec3 u_clampOpt;\n" // half a texel (s, t); edge mode: 1 = extend edge texels, 0 = transparent outside
                + "VIN vec2 v_uv;\n"
                + "void main() {\n"
                + "  if (u_clampN.z <= 0.0) { FRAG_OUT = TEX2D(u_tex, v_uv) * u_color; return; }\n"
                + "  if (u_clampOpt.z < 0.5 && (v_uv.x < u_clampN.x || v_uv.y < u_clampN.y || v_uv.x >= u_clampN.z || v_uv.y >= u_clampN.w)) { FRAG_OUT = vec4(0.0); return; }\n"
                + "  FRAG_OUT = TEX2D(u_tex, clamp(v_uv, u_clampN.xy + u_clampOpt.xy, u_clampN.zw - u_clampOpt.xy)) * u_color;\n"
                + "}\n";
        String fsDrawTex = "uniform sampler2D u_tex;\n"
                + "uniform vec4 u_color;\n"
                + "uniform vec4 u_rect;\n"  // Xs, Ys, Ws, Hs (window pixels)
                + "uniform vec4 u_crop;\n"  // Ucr, Vcr, Wcr, Hcr (texels, signed)
                + "uniform vec2 u_texSize;\n" // Wt, Ht
                + "uniform vec4 u_clamp;\n"
                + "uniform float u_edge;\n"  // HD: 1 = extend the frame's edge texels, 0 = transparent outside it   // HD mode only: frame rect in texels (x0, y0, x1, y1), samples clamped to its edge texels; z <= 0 = off
                + "void main() {\n"
                + "  float s = (u_crop.x + (gl_FragCoord.x - u_rect.x) * (u_crop.z / u_rect.z)) / u_texSize.x;\n"
                + "  float t = (u_crop.y + (gl_FragCoord.y - u_rect.y) * (u_crop.w / u_rect.w)) / u_texSize.y;\n"
                + "  if (u_clamp.z > 0.0) {\n"
                + "    vec2 tc = vec2(s, t) * u_texSize;\n"
                + "    if (u_edge < 0.5 && (tc.x < u_clamp.x || tc.y < u_clamp.y || tc.x >= u_clamp.z || tc.y >= u_clamp.w)) { FRAG_OUT = vec4(0.0); return; }\n"
                + "    tc = clamp(tc, u_clamp.xy + 0.5, u_clamp.zw - 0.5);\n"
                + "    s = tc.x / u_texSize.x;\n"
                + "    t = tc.y / u_texSize.y;\n"
                + "  }\n"
                + "  FRAG_OUT = TEX2D(u_tex, vec2(s, t)) * u_color;\n"
                + "}\n";
        String fsFlat = "uniform vec4 u_color;\n"
                + "void main() { FRAG_OUT = u_color; }\n";
        String fsVc = "VIN vec4 v_color;\n"
                + "void main() { FRAG_OUT = v_color; }\n";
        texShader = compile(vs, fsTex, glsl150);
        drawTexShader = compile(vs, fsDrawTex, glsl150);
        flatShader = compile(vs, fsFlat, glsl150);
        vcShader = compile(vs, fsVc, glsl150);
        mesh = new Mesh(false, MAX_VERTS, 0,
                new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"),
                new VertexAttribute(VertexAttributes.Usage.TextureCoordinates, 2, "a_texCoord0"),
                new VertexAttribute(VertexAttributes.Usage.ColorUnpacked, 4, "a_color"));
    }

    private static ShaderProgram compile(String vs, String fs, boolean glsl150) {
        String vPre, fPre;
        if (glsl150) {
            // desktop GL 3.2 core (libGDX GL30 emulation): GLSL 1.50
            vPre = "#version 150\n#define ATTR in\n#define VOUT out\n";
            fPre = "#version 150\n#define VIN in\nout vec4 fragOut;\n#define FRAG_OUT fragOut\n#define TEX2D texture\n";
        } else {
            // GLSL ES 1.00 / desktop GLSL 1.10; highp where the fragment stage has it (texel addressing, gl_FragCoord)
            vPre = "#define ATTR attribute\n#define VOUT varying\n";
            fPre = "#ifdef GL_ES\n#ifdef GL_FRAGMENT_PRECISION_HIGH\nprecision highp float;\n#else\nprecision mediump float;\n"
                    + "#endif\n#endif\n#define VIN varying\n#define FRAG_OUT gl_FragColor\n#define TEX2D texture2D\n";
        }
        ShaderProgram p = new ShaderProgram(vPre + vs, fPre + fs);
        if (!p.isCompiled()) {
            throw new GdxRuntimeException("GdxRenderer shader: " + p.getLog());
        }
        return p;
    }

    /**
     * SimpleGLRenderer.onSurfaceChanged + initGLState: glViewport(0, 0, width, height), glOrthof(0, viewWidth, 0,
     * viewHeight, 0, 1), scaleX = width / viewWidth, scaleY = height / viewHeight (float division, as in the smali).
     * The width / height used for the viewport and the glDrawTexfOES window coordinates are framebuffer pixels: when the
     * caller passes the logical window size (Gdx.graphics.getWidth / getHeight) the back-buffer size is used instead, so
     * HiDPI back buffers behave like the Android surface; any other size is taken as given (e.g. an FBO).
     */
    /** Window pixels per view unit (DEBUG_ONLY draw dumps). */
    public float scaleX() { return scaleX; }

    public float scaleY() { return scaleY; }

    public void resize(int screenWidth, int screenHeight, int viewWidth, int viewHeight) {
        resize(screenWidth, screenHeight, viewWidth, viewHeight, 0, 0, screenWidth, screenHeight);
    }

    /**
     * PORT (PLATFORM_ADAPTER, 2026-12-01): the view drawn into the rectangle (fitX, fitY, fitW, fitH) of the window
     * (logical units, y from the top) with black bars around it. The game's view size is fixed once it has laid itself
     * out (TiledLevel and the screen layouts keep the width they started with), so a window whose shape changes later
     * shows the same view scaled to fit instead of a misaligned one. The fit rectangle is the whole window normally.
     */
    public void resize(int screenWidth, int screenHeight, int viewWidth, int viewHeight, int fitX, int fitY, int fitW, int fitH) {
        float bx = 1f, by = 1f;
        if (screenWidth == Gdx.graphics.getWidth() && screenHeight == Gdx.graphics.getHeight()
                && Gdx.graphics.getBackBufferWidth() > 0 && Gdx.graphics.getBackBufferHeight() > 0) {
            bx = Gdx.graphics.getBackBufferWidth() / (float) screenWidth;
            by = Gdx.graphics.getBackBufferHeight() / (float) screenHeight;
        }
        this.fullWidth = Math.round(screenWidth * bx);
        this.fullHeight = Math.round(screenHeight * by);
        int pw = Math.round(fitW * bx);
        int ph = Math.round(fitH * by);
        this.offsetX = Math.round(fitX * bx);
        this.offsetY = fullHeight - ph - Math.round(fitY * by); // GL counts from the bottom
        this.pixelWidth = pw;
        this.pixelHeight = ph;
        this.viewWidth = viewWidth;
        this.viewHeight = viewHeight;
        scaleX = ((float) pw) / ((float) viewWidth);
        scaleY = ((float) ph) / ((float) viewHeight);
        viewProj.setToOrtho(0.0f, viewWidth, 0.0f, viewHeight, 0.0f, 1.0f);
        pixelProj.setToOrtho(0.0f, pw, 0.0f, ph, 0.0f, 1.0f);
    }

    // ---------------------------------------------------------------- uploads / deletions (any thread)

    /** SimpleGLRenderer.markImageForUpload. GL work happens in render(). */
    @Override
    public void upload(fgolImage image_to_upload) {
        synchronized (queueLock) {
            for (int i = 0; i < vecImagesToUpload.size(); i++) {
                if (vecImagesToUpload.elementAt(i) == image_to_upload) {
                    return;
                }
            }
            vecImagesToUpload.addElement(image_to_upload);
        }
    }

    /** SimpleGLRenderer.markImageForDeletion. GL work happens in render(). */
    @Override
    public void delete(fgolImage image_to_delete) {
        synchronized (queueLock) {
            for (int i = 0; i < vecImagesToDelete.size(); i++) {
                if (vecImagesToDelete.elementAt(i) == image_to_delete) {
                    return;
                }
            }
            vecImagesToDelete.addElement(image_to_delete);
        }
    }

    private void processImageUploadAndDeletions() {
        Object[] toDelete;
        Object[] toUpload;
        synchronized (queueLock) {
            if (vecImagesToDelete.size() == 0 && vecImagesToUpload.size() == 0) {
                return;
            }
            toDelete = vecImagesToDelete.toArray();
            toUpload = vecImagesToUpload.toArray();
            vecImagesToDelete.removeAllElements();
            vecImagesToUpload.removeAllElements();
        }
        for (int i = 0; i < toDelete.length; i++) {
            deleteTexureFromCache(((fgolImage) toDelete[i]).resourceID);
        }
        for (int i = 0; i < toUpload.length; i++) {
            setGLTexture((fgolImage) toUpload[i]);
        }
    }

    // ---------------------------------------------------------------- frame

    /** SimpleGLRenderer / BatchGLRenderer.onDrawFrame (after GLGameView.process(), which the launcher runs first). */
    public void render(Vector drawList) {
        GL20 gl = Gdx.gl20;
        this.vecPending = drawList;
        this.loadingTextures = false;
        if (HdTextures.active()) uploadOnePreloadedHdPage(); // HD preload (one page per frame)
        // State the original set once (onSurfaceCreated / onSurfaceChanged / initGLState); re-asserted per frame because
        // other libGDX code may share the context.
        gl.glViewport(offsetX, offsetY, pixelWidth, pixelHeight);
        gl.glDisable(GL20.GL_DEPTH_TEST);
        gl.glDisable(GL20.GL_DITHER);
        gl.glDisable(GL20.GL_CULL_FACE);
        gl.glDisable(GL20.GL_SCISSOR_TEST);
        gl.glDisable(GL20.GL_STENCIL_TEST);
        gl.glEnable(GL20.GL_BLEND);
        gl.glActiveTexture(GL20.GL_TEXTURE0);
        // DIVERGENCE: the original cleared (0.5, 0.5, 0.5, 1) once in onSurfaceCreated and never in onDrawFrame, so pixels
        // the game does not cover held undefined (device-dependent) content after the first swap. Here they are cleared
        // to that same grey every frame.
        boolean boxed = offsetX != 0 || offsetY != 0 || pixelWidth != fullWidth || pixelHeight != fullHeight;
        if (boxed) { // letterbox: black bars, the game's grey only inside the view
            gl.glClearColor(0f, 0f, 0f, 1.0f);
            gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
            gl.glEnable(GL20.GL_SCISSOR_TEST);
            gl.glScissor(offsetX, offsetY, pixelWidth, pixelHeight);
        }
        gl.glClearColor(0.5f, 0.5f, 0.5f, 1.0f);
        gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        if (boxed) gl.glDisable(GL20.GL_SCISSOR_TEST);
        processImageUploadAndDeletions();
        if (this.vecPending != null) {
            last_blend_mode = -1;
            setGLBlendMode(0);
            this.glState = 0;
            int i = 0;
            while (i < this.vecPending.size()) {
                Object obj = this.vecPending.elementAt(i);
                if (obj instanceof Sprite) {
                    // the original computes getSpriteBatchLength(i) here and discards it (Sprites are never batched)
                    drawSprite((Sprite) obj);
                } else if (obj instanceof SpriteEx) {
                    int batch_length = getSpriteExBatchLength(i);
                    if (batch_length == 1 || HdTextures.active()) {
                        drawSpriteEx((SpriteEx) obj);
                    } else {
                        i += drawSpriteExs(i, batch_length) - 1;
                    }
                } else if (obj instanceof Line2D) {
                    int batch_length2 = getLineBatchLength(i);
                    if (batch_length2 == 1) {
                        drawLine2D((Line2D) obj);
                    } else {
                        i += drawLines2D(i, batch_length2) - 1;
                    }
                } else if (obj instanceof Triangle2D) {
                    int batch_length3 = getTriangleBatchLength(i);
                    if (batch_length3 == 1) {
                        drawTriangle2D((Triangle2D) obj);
                    } else {
                        i += drawTriangles2D(i, batch_length3) - 1;
                    }
                } else if (obj instanceof Triangle2DVertexColoured) {
                    int batch_length4 = getTriangleVertexColouredBatchLength(i);
                    if (batch_length4 == 1) {
                        drawTriangle2DVertexColoured((Triangle2DVertexColoured) obj);
                    } else {
                        i += drawTriangles2DVertexColoured(i, batch_length4) - 1;
                    }
                } else if (obj instanceof BlendMode) {
                    setGLBlendMode(((BlendMode) obj).blendMode);
                } else if (obj instanceof PODModel) {
                    // NO-OP path: PODModel is never constructed by the game (see PODModel.java); render() is empty.
                    ((PODModel) obj).render(Host.lastFrameTime);
                    initGLState();
                }
                i++;
            }
        }
    }

    /**
     * SimpleGLRenderer.initGLState as far as it is observable here: blend func back to normal and the current colour to
     * white, without touching the last_blend_mode / last_colour caches (as the original). Its glEnable(GL_TEXTURE_2D)
     * side effect on glState 2 / 3 is not emulated (only reachable through PODModel, which is unreachable).
     */
    private void initGLState() {
        Gdx.gl20.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void dispose() {
        for (int i = 0; i < cMaxResID; i++) {
            if (textureCache[i] != -1) {
                Gdx.gl20.glDeleteTexture(textureCache[i]);
                textureCache[i] = -1;
                textureCacheInfo[i] = null;
            }
        }
        HdTextures.forgetTextures(); // the HD names belong to this GL context
        texShader.dispose();
        drawTexShader.dispose();
        flatShader.dispose();
        vcShader.dispose();
        mesh.dispose();
    }

    // ---------------------------------------------------------------- batching (BatchGLRenderer, unchanged)

    private int getLineBatchLength(int start) {
        Line2D line = (Line2D) this.vecPending.elementAt(start);
        int last_colour = line.colour;
        int last_x = line.x1;
        int last_y = line.y1;
        int size = this.vecPending.size();
        for (int i = start + 1; i < size; i++) {
            Object obj = this.vecPending.elementAt(i);
            if (obj instanceof Line2D) {
                Line2D line2 = (Line2D) obj;
                if (line2.colour != last_colour || line2.x0 != last_x || line2.y0 != last_y) {
                    return i - start;
                }
                last_x = line2.x1;
                last_y = line2.y1;
            } else {
                return i - start;
            }
        }
        return 1; // as shipped: a run reaching the end of the list is drawn one by one
    }

    private int getTriangleBatchLength(int start) {
        Triangle2D tri = (Triangle2D) this.vecPending.elementAt(start);
        int last_colour = tri.colour;
        int size = this.vecPending.size();
        for (int i = start + 1; i < size; i++) {
            Object obj = this.vecPending.elementAt(i);
            if (obj instanceof Triangle2D) {
                if (((Triangle2D) obj).colour != last_colour) {
                    return i - start;
                }
            } else {
                return i - start;
            }
        }
        return 1;
    }

    private int getTriangleVertexColouredBatchLength(int start) {
        int size = this.vecPending.size();
        for (int i = start + 1; i < size; i++) {
            if (!(this.vecPending.elementAt(i) instanceof Triangle2DVertexColoured)) {
                return i - start;
            }
        }
        return 1;
    }

    private int getSpriteExBatchLength(int start) {
        SpriteEx spr = (SpriteEx) this.vecPending.elementAt(start);
        int texid = spr.image.resourceID;
        int col = spr.c;
        int size = this.vecPending.size();
        for (int i = start + 1; i < size; i++) {
            Object obj = this.vecPending.elementAt(i);
            if (obj instanceof SpriteEx) {
                SpriteEx spr2 = (SpriteEx) obj;
                if (spr2.image.resourceID != texid || spr2.c != col) {
                    return i - start;
                }
            } else {
                return i - start;
            }
        }
        return 1;
    }

    private int drawLines2D(int start, int batch_length) {
        if (this.glState != 2) {
            setGLState(2);
        }
        Line2D line = (Line2D) this.vecPending.elementAt(start);
        setGLColor(line.colour);
        if (batch_length + 1 > cMaxPolygonsPerDraw * 3) {
            batch_length = (cMaxPolygonsPerDraw * 3) - 1;
        }
        line_pts[0] = line.x0;
        line_pts[1] = this.viewHeight - line.y0;
        line_pts[2] = 0.0f;
        int index = 3;
        for (int i = 0; i < batch_length; i++) {
            Line2D line2 = (Line2D) this.vecPending.elementAt(start + i);
            line_pts[index++] = line2.x1;
            line_pts[index++] = this.viewHeight - line2.y1;
            line_pts[index++] = 0.0f;
        }
        int indices = index / 3;
        drawArrays(GL20.GL_LINE_STRIP, line_pts, null, null, indices);
        return indices - 1;
    }

    private int drawTriangles2D(int start, int batch_length) {
        Triangle2D triangle = (Triangle2D) this.vecPending.elementAt(start);
        if (this.glState != 2) {
            setGLState(2);
        }
        setGLColor(triangle.colour);
        if (batch_length > cMaxPolygonsPerDraw) {
            batch_length = cMaxPolygonsPerDraw;
        }
        int index = 0;
        for (int i = 0; i < batch_length; i++) {
            Triangle2D t = (Triangle2D) this.vecPending.elementAt(start + i);
            index = putTriangle(index, t.x0, t.y0, t.x1, t.y1, t.x2, t.y2);
        }
        drawArrays(GL20.GL_TRIANGLES, triangle_pts, null, null, index / 3);
        return index / 9;
    }

    private int drawTriangles2DVertexColoured(int start, int batch_length) {
        if (this.glState != 3) {
            setGLState(3);
        }
        if (batch_length > cMaxPolygonsPerDraw) {
            batch_length = cMaxPolygonsPerDraw;
        }
        int colourIndex = 0;
        int index = 0;
        for (int i = 0; i < batch_length; i++) {
            Triangle2DVertexColoured t = (Triangle2DVertexColoured) this.vecPending.elementAt(start + i);
            colourIndex = putVertexColours(colourIndex, t.c0, t.c1, t.c2);
            index = putTriangle(index, t.x0, t.y0, t.x1, t.y1, t.x2, t.y2);
        }
        drawArrays(GL20.GL_TRIANGLES, triangle_pts, null, colour_pts, index / 3);
        return index / 9;
    }

    private int drawSpriteExs(int start, int batch_length) {
        if (this.glState != 4) {
            setGLState(4);
        }
        SpriteEx spr = (SpriteEx) this.vecPending.elementAt(start);
        setGLColor(spr.c);
        if (!setGLTexture(spr.image)) {
            return batch_length;
        }
        float oo_width = spr.image.ooWidth;
        float oo_height = spr.image.ooHeight;
        if (batch_length * 2 > cMaxPolygonsPerDraw) {
            batch_length = cMaxPolygonsPerDraw / 2;
        }
        int index = 0;
        for (int i = 0; i < batch_length; i++) {
            SpriteEx spr2 = (SpriteEx) this.vecPending.elementAt(start + i);
            // the batch uses the first sprite's ooWidth / ooHeight and each sprite's own compressedFormat, as shipped
            index = putSpriteEx(index, spr2, oo_width, oo_height);
        }
        drawArrays(GL20.GL_TRIANGLES, triangle_pts, line_pts, null, index / 3);
        return index / 18;
    }

    // ---------------------------------------------------------------- single primitives (SimpleGLRenderer, unchanged)

    private void drawLine2D(Line2D line) {
        if (this.glState != 2) {
            setGLState(2);
        }
        setGLColor(line.colour);
        line_pts[0] = line.x0;
        line_pts[1] = this.viewHeight - line.y0;
        line_pts[2] = 0.0f;
        line_pts[3] = line.x1;
        line_pts[4] = this.viewHeight - line.y1;
        line_pts[5] = 0.0f;
        drawArrays(GL20.GL_LINE_STRIP, line_pts, null, null, 2);
    }

    private void drawTriangle2D(Triangle2D t) {
        if (this.glState != 2) {
            setGLState(2);
        }
        setGLColor(t.colour);
        putTriangle(0, t.x0, t.y0, t.x1, t.y1, t.x2, t.y2);
        drawArrays(GL20.GL_TRIANGLE_STRIP, triangle_pts, null, null, 3);
    }

    private void drawTriangle2DVertexColoured(Triangle2DVertexColoured t) {
        if (this.glState != 3) {
            setGLState(3);
        }
        putVertexColours(0, t.c0, t.c1, t.c2);
        putTriangle(0, t.x0, t.y0, t.x1, t.y1, t.x2, t.y2);
        drawArrays(GL20.GL_TRIANGLE_STRIP, triangle_pts, null, colour_pts, 3);
    }

    private int putTriangle(int index, int x0, int y0, int x1, int y1, int x2, int y2) {
        triangle_pts[index++] = x0;
        triangle_pts[index++] = this.viewHeight - y0;
        triangle_pts[index++] = 0.0f;
        triangle_pts[index++] = x1;
        triangle_pts[index++] = this.viewHeight - y1;
        triangle_pts[index++] = 0.0f;
        triangle_pts[index++] = x2;
        triangle_pts[index++] = this.viewHeight - y2;
        triangle_pts[index++] = 0.0f;
        return index;
    }

    /** As shipped: the colour array takes the LOW byte as red and bits 16..23 as blue (R / B swapped vs setGLColor). */
    private int putVertexColours(int ci, int c0, int c1, int c2) {
        int[] cs = {c0, c1, c2};
        for (int k = 0; k < 3; k++) {
            int c = cs[k];
            colour_pts[ci++] = (c & 255) / 255.0f;
            colour_pts[ci++] = ((c >> 8) & 255) / 255.0f;
            colour_pts[ci++] = ((c >> 16) & 255) / 255.0f;
            colour_pts[ci++] = ((c >> 24) & 255) / 255.0f;
        }
        return ci;
    }

    private void drawSprite(Sprite spr) {
        if (spr.dw > 0 && spr.dh > 0) {
            if (this.glState != 1) {
                setGLState(1);
            }
            setGLColor(spr.c);
            if (HdTextures.active() && drawSpriteHd(spr)) {
                return;
            }
            if (setGLTexture(spr.image)) {
                // only TRANS_MIRROR (1), TRANS_FLIP (2) and TRANS_ROT180 (6) are honoured, as shipped; the other
                // transform codes draw untransformed
                boolean mirror = spr.trans == 1 || spr.trans == 6;
                boolean flip = spr.trans == 2 || spr.trans == 6;
                int u0 = mirror ? spr.u + spr.w : spr.u;
                int u1 = mirror ? -spr.w : spr.w;
                int v0 = flip ? spr.v : spr.v + spr.h;
                int v1 = flip ? spr.h : -spr.h;
                if (spr.image.compressedFormat == GL_COMPRESSED_RGBA_PVRTC_4BPPV1_IMG || spr.image.compressedFormat == GL_RGBA8_OES) {
                    v0 = spr.image.getHeight() - v0;
                    v1 = -v1;
                }
                float x = spr.x * scaleX;
                float y = (this.viewHeight - (spr.y + spr.dh)) * scaleY;
                float w = spr.dw * scaleX;
                float h = spr.dh * scaleY;
                int ix = (int) x;
                int iy = (int) y;
                int iw = (int) w;
                int ih = (int) h;
                float dx = ((spr.x + spr.dw) * scaleX) - (ix + iw);
                float dy = ((this.viewHeight - spr.y) * scaleY) - (iy + ih);
                drawTexOES(ix, iy, iw + ((int) dx), ih + ((int) dy), u0, v0, u1, v1, spr.image);
            }
        }
    }

    /**
     * glTexParameteriv(GL_TEXTURE_CROP_RECT_OES, {u0, v0, u1, v1}) + glDrawTexfOES(x, y, 0, w, h) (window coordinates,
     * not affected by the matrices). The original passes the integers converted to float, so the rectangle is
     * pixel-aligned: the quad covers exactly the fragments whose centres lie inside it.
     */
    private void drawTexOES(int x, int y, int w, int h, int ucr, int vcr, int wcr, int hcr, fgolImage image) {
        drawTexOES(x, y, w, h, (float) ucr, (float) vcr, (float) wcr, (float) hcr, image, 0f, 0f, 0f, 0f, 0f);
    }

    private void drawTexOES(int x, int y, int w, int h, float ucr, float vcr, float wcr, float hcr, fgolImage image,
                            float cx0, float cy0, float cx1, float cy1, float edge) {
        if (w <= 0 || h <= 0) {
            return; // GL_INVALID_VALUE in OES_draw_texture: nothing is drawn
        }
        GL20 gl = Gdx.gl20;
        int n = 0;
        n = putVertex(n, x, y, 0.0f, 0.0f);
        n = putVertex(n, x + w, y, 0.0f, 0.0f);
        n = putVertex(n, x + w, y + h, 0.0f, 0.0f);
        n = putVertex(n, x, y, 0.0f, 0.0f);
        n = putVertex(n, x + w, y + h, 0.0f, 0.0f);
        putVertex(n, x, y + h, 0.0f, 0.0f);
        ShaderProgram p = drawTexShader;
        p.bind();
        gl.glUniformMatrix4fv(p.getUniformLocation("u_proj"), 1, false, pixelProj.val, 0);
        gl.glUniform1i(p.getUniformLocation("u_tex"), 0);
        gl.glUniform4f(p.getUniformLocation("u_color"), curR, curG, curB, curA);
        // gl_FragCoord counts from the framebuffer corner, the rectangle from the view's corner: add the letterbox offset
        gl.glUniform4f(p.getUniformLocation("u_rect"), x + offsetX, y + offsetY, w, h);
        gl.glUniform4f(p.getUniformLocation("u_crop"), ucr, vcr, wcr, hcr);
        gl.glUniform2f(p.getUniformLocation("u_texSize"), image.getWidth(), image.getHeight());
        gl.glUniform4f(p.getUniformLocation("u_clamp"), cx0, cy0, cx1, cy1);
        gl.glUniform1f(p.getUniformLocation("u_edge"), edge);
        mesh.setVertices(verts, 0, 6 * STRIDE);
        mesh.render(p, GL20.GL_TRIANGLES, 0, 6);
    }

    private int putVertex(int n, float x, float y, float u, float v) {
        int o = n * STRIDE;
        verts[o] = x;
        verts[o + 1] = y;
        verts[o + 2] = u;
        verts[o + 3] = v;
        verts[o + 4] = 1.0f;
        verts[o + 5] = 1.0f;
        verts[o + 6] = 1.0f;
        verts[o + 7] = 1.0f;
        return n + 1;
    }

    // ---------------------------------------------------------------- HD mode (NEW, MODERN_VISUAL_ENHANCEMENT, D5)

    /** Clamp rect for texShader in normalised s,t (x0, y0, x1, y1) and half a texel (s, t); [2] <= 0 = off. */
    private final float[] clampN = new float[7];

    /** Binds the HD texture of e (same upload code and filter as the SD image); false when it is unavailable. */
    private boolean bindHd(HdTextures.Entry e, fgolImage sd) {
        Integer tex = HdTextures.texture(e.hdFile);
        if (tex == null) {
            fgolImage img = HdTextures.image(e.hdFile);
            if (img == null) return false;
            int id = loadTexureFromImage(img);
            if (id == -1) {
                HdTextures.markFailed(e.hdFile);
                return false;
            }
            HdTextures.putTexture(e.hdFile, id);
            HdTextures.setFilter(id, img.pointSampling ? GL20.GL_NEAREST : GL20.GL_LINEAR);
            tex = id;
            last_texture = -2; // loadTexureFromImage bound it; force the bookkeeping below to match
        }
        if (last_texture != tex) {
            last_texture = tex;
            Gdx.gl20.glBindTexture(GL20.GL_TEXTURE_2D, tex);
        }
        // the SD image's filter (GL_NEAREST for the level tiles, as the original set per image)
        int want = sd.pointSampling ? GL20.GL_NEAREST : GL20.GL_LINEAR;
        Integer have = HdTextures.filter(tex);
        if (have == null || have != want) {
            Gdx.gl20.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, want);
            Gdx.gl20.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, want);
            HdTextures.setFilter(tex, want);
        }
        return true;
    }

    /** HD preload: at most one decoded page uploaded per frame (the decoding happens on the preload thread). */
    private void uploadOnePreloadedHdPage() {
        HdTextures.startPreload();
        Object[] r = HdTextures.pollReady();
        if (r == null) return;
        String file = (String) r[0];
        if (HdTextures.texture(file) != null) return;
        fgolImage img = (fgolImage) r[1];
        HdTextures.adopt(file, img);
        int id = loadTexureFromImage(img);
        if (id == -1) {
            HdTextures.markFailed(file);
        } else {
            HdTextures.putTexture(file, id);
            HdTextures.setFilter(id, GL20.GL_LINEAR);
        }
        last_texture = -2; // loadTexureFromImage changed the binding
    }

    /**
     * drawSprite with the HD texture: the same window rectangle (computed exactly as the SD path), the crop rectangle
     * mapped through the frame map with the same mirror / flip / raw-row rules, sampling limited to the HD frame.
     */
    private boolean drawSpriteHd(Sprite spr) {
        HdTextures.Entry e = HdTextures.find(spr.image, spr.u, spr.v, spr.w, spr.h);
        if (e == null || spr.image.compressedFormat != GL_RGBA8_OES) return false;
        fgolImage hd = HdTextures.image(e.hdFile);
        if (hd == null || !bindHd(e, spr.image)) return false;
        boolean mirror = spr.trans == 1 || spr.trans == 6;
        boolean flip = spr.trans == 2 || spr.trans == 6;
        float uL = e.u(spr.u), uR = e.u(spr.u + spr.w);
        float vT = e.v(spr.v), vB = e.v(spr.v + spr.h); // top-down HD texels
        float u0 = mirror ? uR : uL;
        float u1 = mirror ? -(uR - uL) : (uR - uL);
        float v0 = flip ? vT : vB;
        float v1 = flip ? (vB - vT) : -(vB - vT);
        float H = hd.getHeight();
        v0 = H - v0; // raw texture rows are stored bottom-up (as in the SD path)
        v1 = -v1;
        float x = spr.x * scaleX;
        float y = (this.viewHeight - (spr.y + spr.dh)) * scaleY;
        float w = spr.dw * scaleX;
        float h = spr.dh * scaleY;
        int ix = (int) x;
        int iy = (int) y;
        int iw = (int) w;
        int ih = (int) h;
        float dx = ((spr.x + spr.dw) * scaleX) - (ix + iw);
        float dy = ((this.viewHeight - spr.y) * scaleY) - (iy + ih);
        drawTexOES(ix, iy, iw + ((int) dx), ih + ((int) dy), u0, v0, u1, v1, hd, e.hx0, H - e.hy1, e.hx1, H - e.hy0, e.edge ? 1f : 0f);
        return true;
    }

    /** drawSpriteEx with the HD texture: the same quad, UVs mapped through the frame map, sampling limited to the frame. */
    private boolean drawSpriteExHd(SpriteEx spr) {
        HdTextures.Entry e = HdTextures.find(spr.image, spr.u, spr.v, spr.w, spr.h);
        if (e == null || spr.image.compressedFormat != GL_RGBA8_OES) return false;
        fgolImage hd = HdTextures.image(e.hdFile);
        if (hd == null || !bindHd(e, spr.image)) return false;
        float W = hd.getWidth(), H = hd.getHeight();
        int index = putSpriteEx(0, spr, spr.image.ooWidth, spr.image.ooHeight); // SD geometry, SD UVs overwritten below
        float u0 = e.u(spr.u) / W, u1 = e.u(spr.u + spr.w) / W;
        float v0 = 1.0f - e.v(spr.v) / H, v1 = 1.0f - e.v(spr.v + spr.h) / H; // raw rows bottom-up, as putSpriteEx
        if (spr.trans == 1) {
            float t = u0;
            u0 = u1;
            u1 = t;
        }
        // putSpriteEx's vertex order: (u0,v0) (u1,v0) (u1,v1) (u0,v0) (u1,v1) (u0,v1)
        float[] uv = line_pts;
        uv[0] = u0; uv[1] = v0; uv[2] = u1; uv[3] = v0; uv[4] = u1; uv[5] = v1;
        uv[6] = u0; uv[7] = v0; uv[8] = u1; uv[9] = v1; uv[10] = u0; uv[11] = v1;
        clampN[0] = e.hx0 / W;
        clampN[1] = 1.0f - e.hy1 / H;
        clampN[2] = e.hx1 / W;
        clampN[3] = 1.0f - e.hy0 / H;
        clampN[4] = 0.5f / W;
        clampN[5] = 0.5f / H;
        clampN[6] = e.edge ? 1f : 0f;
        drawArrays(GL20.GL_TRIANGLES, triangle_pts, line_pts, null, index / 3);
        clampN[2] = 0.0f; // off again for every other textured draw
        return true;
    }

    private void drawSpriteEx(SpriteEx spr) {
        if (this.glState != 4) {
            setGLState(4);
        }
        setGLColor(spr.c);
        if (HdTextures.active() && drawSpriteExHd(spr)) {
            return;
        }
        if (setGLTexture(spr.image)) {
            int index = putSpriteEx(0, spr, spr.image.ooWidth, spr.image.ooHeight);
            drawArrays(GL20.GL_TRIANGLES, triangle_pts, line_pts, null, index / 3);
        }
    }

    /** The SpriteEx quad of drawSpriteEx / drawSpriteExs: 6 vertices (x, y, 0) into triangle_pts, (u, v) into line_pts. */
    private int putSpriteEx(int index, SpriteEx spr, float oo_width, float oo_height) {
        float u0 = spr.u * oo_width;
        float v0 = spr.v * oo_height;
        float u1 = (spr.u + spr.w) * oo_width;
        float v1 = (spr.v + spr.h) * oo_height;
        if (spr.image.compressedFormat == GL_COMPRESSED_RGBA_PVRTC_4BPPV1_IMG || spr.image.compressedFormat == GL_RGBA8_OES) {
            v0 = 1.0f - v0;
            v1 = 1.0f - v1;
        }
        float scale = spr.s * 1.5258789E-5f * 0.5f;
        float rx = spr.w * scale;
        float ry = spr.h * scale;
        float x = spr.x;
        float y = this.viewHeight - spr.y;
        if (spr.trans == 1) {
            // a real swap in the smali (jadx printed it as u0 = u1; u1 = u0)
            float tmp = u0;
            u0 = u1;
            u1 = tmp;
        }
        float sinr = FixedPoint.sinLut(spr.r) * 1.5258789E-5f;
        float cosr = FixedPoint.sinLut(spr.r + 4194304) * 1.5258789E-5f;
        float xsize_cosr = rx * cosr;
        float xsize_sinr = rx * sinr;
        float ysize_cosr = ry * cosr;
        float ysize_sinr = ry * sinr;
        float p0x = (-xsize_cosr) + ysize_sinr;
        float p0y = (-ysize_cosr) + (-xsize_sinr);
        float p1x = xsize_cosr + ysize_sinr;
        float p1y = (-ysize_cosr) + xsize_sinr;
        float p2x = xsize_cosr + (-ysize_sinr);
        float p2y = ysize_cosr + xsize_sinr;
        float p3x = (-xsize_cosr) + (-ysize_sinr);
        float p3y = ysize_cosr + (-xsize_sinr);
        int uv = (index / 3) * 2;
        index = putXY(index, x + p0x, y - p0y);
        line_pts[uv++] = u0;
        line_pts[uv++] = v0;
        index = putXY(index, x + p1x, y - p1y);
        line_pts[uv++] = u1;
        line_pts[uv++] = v0;
        index = putXY(index, x + p2x, y - p2y);
        line_pts[uv++] = u1;
        line_pts[uv++] = v1;
        index = putXY(index, x + p0x, y - p0y);
        line_pts[uv++] = u0;
        line_pts[uv++] = v0;
        index = putXY(index, x + p2x, y - p2y);
        line_pts[uv++] = u1;
        line_pts[uv++] = v1;
        index = putXY(index, x + p3x, y - p3y);
        line_pts[uv++] = u0;
        line_pts[uv] = v1;
        return index;
    }

    private int putXY(int index, float x, float y) {
        triangle_pts[index++] = x;
        triangle_pts[index++] = y;
        triangle_pts[index++] = 0.0f;
        return index;
    }

    // ---------------------------------------------------------------- GL 1.1 state emulation

    /** SimpleGLRenderer.setGLState: the colour / cache resets of each transition (the client-state toggles are implied
     * by which shader drawArrays picks for the state). */
    private void setGLState(int new_state) {
        if (this.glState != new_state) {
            switch (new_state) {
                case 1:
                    glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                    last_texture = -1;
                    last_colour = -1;
                    break;
                case 2:
                case 3:
                    last_colour = -1;
                    glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                    break;
                case 4:
                    glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                    last_texture = -1;
                    last_colour = -1;
                    break;
            }
            this.glState = new_state;
        }
    }

    private void glColor4f(float r, float g, float b, float a) {
        // glColor4f clamps to [0, 1]
        curR = clamp01(r);
        curG = clamp01(g);
        curB = clamp01(b);
        curA = clamp01(a);
    }

    private static float clamp01(float f) {
        return f < 0.0f ? 0.0f : (f > 1.0f ? 1.0f : f);
    }

    private void setGLBlendMode(int blend_mode) {
        if (blend_mode != last_blend_mode) {
            switch (blend_mode) {
                case 0:
                    Gdx.gl20.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
                    break;
                case 1:
                    Gdx.gl20.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
                    break;
            }
            last_blend_mode = blend_mode;
        }
    }

    /** SimpleGLRenderer.setGLColor: ARGB int, * (1 / 255) as a float multiply (0.003921569f), as shipped. */
    private void setGLColor(int c) {
        if (c != last_colour) {
            glColor4f(((c >> 16) & 255) * cOO255, ((c >> 8) & 255) * cOO255, (c & 255) * cOO255, ((c >> 24) & 255) * cOO255);
            last_colour = c;
        }
    }

    /**
     * glVertexPointer(3, ...) [+ glTexCoordPointer(2, ...)] [+ glColorPointer(4, ...)] + glDrawArrays. The shader is the
     * one the current glState stands for: 2 flat colour, 3 colour array, 4 texture * colour.
     */
    private void drawArrays(int mode, float[] xyz, float[] uv, float[] rgba, int count) {
        if (count <= 0) {
            return;
        }
        GL20 gl = Gdx.gl20;
        for (int i = 0; i < count; i++) {
            int o = i * STRIDE;
            verts[o] = xyz[i * 3];
            verts[o + 1] = xyz[i * 3 + 1];
            if (uv != null) {
                verts[o + 2] = uv[i * 2];
                verts[o + 3] = uv[i * 2 + 1];
            } else {
                verts[o + 2] = 0.0f;
                verts[o + 3] = 0.0f;
            }
            if (rgba != null) {
                verts[o + 4] = rgba[i * 4];
                verts[o + 5] = rgba[i * 4 + 1];
                verts[o + 6] = rgba[i * 4 + 2];
                verts[o + 7] = rgba[i * 4 + 3];
            } else {
                verts[o + 4] = 1.0f;
                verts[o + 5] = 1.0f;
                verts[o + 6] = 1.0f;
                verts[o + 7] = 1.0f;
            }
        }
        ShaderProgram p;
        if (glState == 3) {
            p = vcShader;
        } else if (glState == 4) {
            p = texShader;
        } else {
            p = flatShader;
        }
        p.bind();
        gl.glUniformMatrix4fv(p.getUniformLocation("u_proj"), 1, false, viewProj.val, 0);
        if (p != vcShader) {
            gl.glUniform4f(p.getUniformLocation("u_color"), curR, curG, curB, curA);
        }
        if (p == texShader) {
            gl.glUniform1i(p.getUniformLocation("u_tex"), 0);
            gl.glUniform4f(p.getUniformLocation("u_clampN"), clampN[0], clampN[1], clampN[2], clampN[3]);
            gl.glUniform3f(p.getUniformLocation("u_clampOpt"), clampN[4], clampN[5], clampN[6]);
        }
        mesh.setVertices(verts, 0, count * STRIDE);
        mesh.render(p, mode, 0, count);
    }

    // ---------------------------------------------------------------- textures (SimpleGLRenderer, unchanged logic)

    private void deleteTexureFromCache(int resID) {
        int index = resID & 65535;
        // DIVERGENCE (crash only): the original indexed without a bound check (index >= 512 threw); ids here are < 512
        if (index >= cMaxResID) {
            return;
        }
        if (textureCache[index] != -1) {
            Gdx.gl20.glDeleteTexture(textureCache[index]);
            if (last_texture == textureCache[index]) {
                last_texture = -1; // the GL unbinds a deleted bound texture; keep the bind cache honest
            }
            textureCache[index] = -1;
            textureCacheInfo[index] = null;
        }
    }

    private int getTextureFromCache(int resID) {
        int index = resID & 65535;
        if (index < 0 || index >= cMaxResID) {
            return -1;
        }
        return textureCache[index];
    }

    private void setTextureInCache(fgolImage image, int texID) {
        int index = image.resourceID & 65535;
        if (index >= 0 && index < cMaxResID) {
            textureCache[index] = texID;
        }
    }

    private boolean setGLTexture(fgolImage image) {
        if (image.invalidated) {
            deleteTexureFromCache(image.resourceID);
            image.invalidated = false;
        }
        int textureID = getTextureFromCache(image.resourceID);
        if (textureID == -1) {
            textureID = loadTexureFromImage(image);
            setTextureInCache(image, textureID);
            // loadTexureFromImage changed the binding. DIVERGENCE (failure case only): the original kept last_texture,
            // so after a failed load the next sprite of the previously bound texture drew with the deleted name
            // unbound; here the bind cache follows the real binding.
            last_texture = textureID;
        }
        if (textureID == -1) {
            return false;
        }
        if (last_texture != textureID) {
            last_texture = textureID;
            Gdx.gl20.glBindTexture(GL20.GL_TEXTURE_2D, textureID);
        }
        return true;
    }

    private int loadTexureFromImage(fgolImage image) {
        if (!com.fgol.platform.system.Perf.enabled) return loadTexureFromImage0(image);
        long t0 = System.nanoTime();
        try {
            return loadTexureFromImage0(image);
        } finally {
            com.fgol.platform.system.Perf.uploads++;
            com.fgol.platform.system.Perf.uploadNanos += System.nanoTime() - t0;
        }
    }

    private int loadTexureFromImage0(fgolImage image) {
        GL20 gl = Gdx.gl20;
        int generated = gl.glGenTexture(); // mTextureNameWorkspace[0]
        int textureName = generated;
        gl.glBindTexture(GL20.GL_TEXTURE_2D, textureName);
        int filter = image.pointSampling ? GL20.GL_NEAREST : GL20.GL_LINEAR;
        gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, filter);
        gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, filter);
        gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_S, GL20.GL_CLAMP_TO_EDGE);
        gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_T, GL20.GL_CLAMP_TO_EDGE);
        if (image.compressedTexture == null) {
            if (!this.loadingTextures) {
                this.loadingTextures = true;
                this.loadStartTime = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - this.loadStartTime > cMaxTextureLoadTime) {
                gl.glDeleteTexture(textureName);
                return -1;
            }
            // DIVERGENCE: images without a file (createImage(w, h) CPU canvases, which the original uploaded from their
            // android.graphics.Bitmap) have no filename; reload() would throw, so they stay without a texture.
            if (image.filename != null) {
                image.reload();
            }
        }
        // drop errors left by other code so they are not blamed on this upload (the original checked glGetError raw)
        for (int k = 0; k < 16 && gl.glGetError() != GL20.GL_NO_ERROR; k++) {
        }
        if (image.compressedTexture != null) {
            if (image.compressedFormat == GL_RGBA8_OES) {
                int fmt = image.alpha ? GL20.GL_RGBA : GL20.GL_RGB;
                // GL default unpack alignment (4), which the original never changed; libGDX's own Texture uploads set 1
                gl.glPixelStorei(GL20.GL_UNPACK_ALIGNMENT, 4);
                int needed = level0Size(image.getWidth(), image.getHeight(), fmt, image.pixelFormat);
                gl.glTexImage2D(GL20.GL_TEXTURE_2D, 0, fmt, image.getWidth(), image.getHeight(), 0, fmt, image.pixelFormat,
                        directCopy(image.compressedTexture, needed));
                if (gl.glGetError() != GL20.GL_NO_ERROR) {
                    textureName = -1;
                } else {
                    image.compressedTexture = null;
                }
            } else {
                // PVRTC / ATC / DXT: only reachable with non-"_16b" assets; desktop GL rejects these formats, which (as
                // on an Android device without the extension) leaves the image without a texture.
                int size = image.compressedTexture.capacity();
                boolean ok;
                try {
                    gl.glCompressedTexImage2D(GL20.GL_TEXTURE_2D, 0, image.compressedFormat, image.getWidth(), image.getHeight(), 0,
                            size, directCopy(image.compressedTexture, -1));
                    ok = gl.glGetError() == GL20.GL_NO_ERROR;
                } catch (RuntimeException e) {
                    ok = false;
                }
                if (!ok) {
                    textureName = -1;
                } else {
                    image.compressedTexture = null;
                }
            }
        } else {
            textureName = -1;
        }
        if (gl.glGetError() != GL20.GL_NO_ERROR) {
            textureName = -1;
        }
        if (textureName == -1) {
            gl.glDeleteTexture(generated);
        }
        return textureName;
    }

    /** Bytes glTexImage2D reads for level 0 at unpack alignment 4, or -1 when the format / type pair is unknown. */
    private static int level0Size(int w, int h, int format, int type) {
        int bpp;
        switch (type) {
            case GL20.GL_UNSIGNED_SHORT_4_4_4_4:
            case GL20.GL_UNSIGNED_SHORT_5_5_5_1:
            case GL20.GL_UNSIGNED_SHORT_5_6_5:
                bpp = 2;
                break;
            case GL20.GL_UNSIGNED_BYTE:
                bpp = format == GL20.GL_RGBA ? 4 : 3;
                break;
            default:
                return -1;
        }
        if (w <= 0 || h <= 0) {
            return 0;
        }
        int row = w * bpp;
        int stride = (row + 3) & ~3;
        return stride * (h - 1) + row;
    }

    /**
     * The original passed the java.nio buffer straight to GL ES (ByteBuffer.wrap of the file bytes, position 0; Android's
     * GL binding reads a heap buffer's array in memory order). LWJGL needs a direct buffer, so the bytes from the
     * buffer's position are copied as they are (no swizzle, no byte swap: the 16-bit texels are read in host order,
     * little-endian on ARM Android and on x86 / ARM desktops alike). When needed >= 0 exactly that many bytes are given
     * (level 0; zero padding if the file were short, where the original would have read past the array).
     */
    private ByteBuffer directCopy(Buffer src, int needed) {
        ByteBuffer bb = ((ByteBuffer) src).duplicate();
        int avail = bb.remaining();
        int n = needed >= 0 ? needed : avail;
        if (uploadScratch == null || uploadScratch.capacity() < n) {
            uploadScratch = BufferUtils.newByteBuffer(Math.max(n, 65536));
        }
        ByteBuffer dst = uploadScratch;
        dst.clear();
        int copy = Math.min(n, avail);
        if (bb.hasArray()) {
            dst.put(bb.array(), bb.arrayOffset() + bb.position(), copy);
        } else {
            ByteBuffer s = bb.slice();
            s.limit(copy);
            dst.put(s);
        }
        for (int k = copy; k < n; k++) {
            dst.put((byte) 0);
        }
        dst.flip();
        return dst;
    }
}
