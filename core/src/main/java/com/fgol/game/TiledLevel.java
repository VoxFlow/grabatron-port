package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class TiledLevel {
    public static short[][] boundsMapCode = null;
    public static final int cDarkenMaxX = 552;
    public static final int cDarkenMaxY = 28;
    public static final int cDarkenMinX = 25;
    public static final int cDarkenMinY = 12;
    public static final int cMapCodeMaterials = 240;
    public static final int cMapCodePlayerStartPoints = 249;
    private static final int cMaxFoundLayers = 32;
    public static final int cMaxStartPointsPerArea = 20;
    public static final int cSpreadPerTile = 15;
    public static final int cfpCollPixelsPerMetreX = 524288;
    public static final int cfpCollPixelsPerMetreY = 524288;
    public static int fpGameMapScaleX;
    public static int fpGameMapScaleY;
    public static int fpHighestVisibleFloor;
    public static int fpLowestVisibleFloor;
    public static fgolImage imgTiles;
    public static fgolImage imgTiles2;
    public static int[] layersUsedArray;
    public static int[][] mapCeilingData;
    public static int mapCount;
    public static short[][] mapData;
    public static int[][] mapFloorData;
    public static int[] mapHeight;
    public static int[] mapMaterials;
    public static int[] mapSafeSpawnMax;
    public static int[] mapSafeSpawnMin;
    public static int[] mapWidth;
    public static int[] mapXScale;
    public static int[] mapYScale;
    public static String strTileSet;
    public static String strTileSet2;
    public static int[] tileCollisionData;
    public static int tileHeight;
    public static int tileSetHeight;
    public static int tileSetWidth;
    public static int tileWidth;
    public static int[] totalLayerHeight;
    public static int[] totalLayerWidth;
    public static int fpGameCameraX = 0;
    public static int fpGameCameraY = 0;
    public static int fpCameraZoomScale = 65536;
    public static int fpInvCameraZoomScale = 65536;
    public static final int cfpScreenPixelsPerMetreX = (int) (524288 * ((long) (BaseScreen.fp_sx >> 16)));
    public static final int cfpScreenPixelsPerMetreY = (int) (524288 * ((long) (BaseScreen.fp_sy >> 16)));
    public static int fpGameCameraScaleX = cfpScreenPixelsPerMetreX;
    public static int fpGameCameraScaleY = cfpScreenPixelsPerMetreY;
    public static final int cfpMetresPerScreenPixelX = (int) (4294967296L / ((long) cfpScreenPixelsPerMetreX));
    public static final int cfpMetresPerScreenPixelY = (int) (4294967296L / ((long) cfpScreenPixelsPerMetreY));
    public static int fpGameCameraInvScaleX = cfpMetresPerScreenPixelX;
    public static int fpGameCameraInvScaleY = cfpMetresPerScreenPixelY;
    public static final int cfpDisplayWidthMetres = BaseScreen.displayWidth * cfpMetresPerScreenPixelX;
    public static final int cfpDisplayHeightMetres = BaseScreen.displayHeight * cfpMetresPerScreenPixelY;
    public static int fpDisplayWidthMetres = cfpDisplayWidthMetres;
    public static int fpDisplayHeightMetres = cfpDisplayHeightMetres;
    public static final int cfpLayer1Offset = FixedPoint.stringToFP("-0.45");
    public static final int cfpLayer2Offset = FixedPoint.stringToFP("-0.3");
    public static final int cfpHorizonOffset = FixedPoint.stringToFP("9.65") + cfpLayer2Offset;
    public static final int cfpHorizionMagicScale = FixedPoint.stringToFP("1.25") + cfpLayer2Offset;
    public static int[][][] startPoints = (int[][][]) Array.newInstance((Class<?>) Integer.TYPE, 5, 20, 2);
    public static final int[] cStartPointCodes = {255, 252, 249, 250, 251};
    public static int[] numStartPointsInArea = new int[5];
    public static int[] nextStartPointForArea = new int[5];
    public static int m_x = 0;
    public static int m_y = 0;
    public static int cCollisionLayers = 20;
    public static int fpWorldMaxX = 0;
    public static int fpWorldMaxY = 0;
    public static int fpWorldCameraMaxX = 0;
    public static int fpWorldCameraMaxY = 0;
    public static int fp_tileScale = 65536;
    public static int realTileWidth = 0;
    public static int realTileHeight = 0;
    public static int tilesPerTilesetRow = 8;
    public static int[] collResultPosition = new int[2];
    public static int[] collResultNormal = new int[2];
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public static int[] tempPos3 = new int[2];
    public static int[] tempPos4 = new int[2];
    public static CollRequest tempReq = new CollRequest();
    private static int[] vA = new int[2];
    private static int[] vAn = new int[2];
    private static int[] vB = new int[2];
    private static int[] vBn = new int[2];
    private static int[] va = new int[2];
    private static int[] van = new int[2];
    private static int[] vb = new int[2];
    private static int[] vbn = new int[2];
    private static int[] tempFrom = new int[2];
    private static int[] tempTo = new int[2];
    private static int[] tempNormal = new int[2];
    private static int[][] testOrder = {new int[]{1, 3, 2, 0}, new int[]{0, 3, 2, 1}, new int[]{1, 2, 3, 0}, new int[]{1, 3, 2, 0}, new int[]{3, 1, 0, 2}, new int[]{3, 0, 1, 2}, new int[]{2, 1, 0, 3}, new int[]{2, 0, 1, 3}};
    private static int[] foundLayerCache = new int[32];
    private static int foundLayerNum = 0;
    private static int foundLayerBits = 0;
    int[] ptScreenPos = new int[2];
    int[] ptNorm = new int[2];
    int[] fpWorldPos = new int[2];
    int[] fpNorm = new int[2];
    long time = 0;
    public boolean debugCanMoveTo = false;

    public TiledLevel() {
        for (int i = 0; i < 5; i++) {
            nextStartPointForArea[i] = 0;
        }
        nextStartPointForArea[0] = 5;
    }

    public void reload() {
        loadTileset();
    }

    public void unload() {
        unloadTileset();
    }

    public int FP_MUL_AND_CONVERT_TO_INT(int a, int b) {
        long l = ((long) a) * ((long) b);
        return (int) (l < 0 ? -((-l) >> 32) : l >> 32);
    }

    public int FP_MUL_BY_INT_AND_RETURN_INT(int a, int b) {
        long l = ((long) a) * ((long) b);
        return (int) (l >> 16);
    }

    public int getHorizonY() {
        int y0 = (int) ((((long) m_y) * ((long) mapYScale[2])) >> 16);
        int y1 = (int) ((((long) y0) * ((long) fpCameraZoomScale)) >> 16);
        int offset = (int) ((((long) realTileHeight) * ((long) cfpHorizonOffset)) >> 16);
        int offset2 = (int) ((((long) offset) * ((long) fpCameraZoomScale)) >> 16);
        int extra = (int) ((((long) (fpCameraZoomScale - 65536)) * ((long) cfpHorizionMagicScale)) >> 16);
        return y1 + (offset2 - ((int) ((((long) extra) * ((long) realTileHeight)) >> 16))) + (BaseScreen.displayHeight - 320);
    }

    public void drawTiles(fgolGraphics g, int m) {
        if (fpCameraZoomScale != 65536) {
            int w = (realTileWidth * fpCameraZoomScale) >> 16;
            int h = (realTileHeight * fpCameraZoomScale) >> 16;
            drawTilesScaled(g, m, w, h);
            return;
        }
        int x0 = (int) ((((long) m_x) * ((long) mapXScale[m])) >> 16);
        int y0 = (int) ((((long) m_y) * ((long) mapYScale[m])) >> 16);
        int x1 = x0 + (BaseScreen.displayWidth >> 1);
        int y1 = y0 + (BaseScreen.displayHeight >> 1);
        if (m == 1) {
            y1 += (int) ((((long) realTileHeight) * ((long) cfpLayer1Offset)) >> 16);
        } else if (m == 2) {
            y1 += (int) ((((long) realTileHeight) * ((long) cfpLayer2Offset)) >> 16);
        }
        int tilesPerRow = tileSetWidth / realTileWidth;
        int tilesPerCol = tileSetHeight / realTileHeight;
        int maxTile = tilesPerRow * tilesPerCol;
        int min_j = (-y1) / realTileHeight;
        int min_i = (-x1) / realTileWidth;
        int max_j = (BaseScreen.displayHeight / realTileHeight) + min_j + 2;
        int max_i = (BaseScreen.displayWidth / realTileWidth) + min_i + 2;
        if (min_i < 0) {
            min_i = 0;
        } else if (min_i > mapWidth[m]) {
            min_i = mapWidth[m];
        }
        if (max_i < 0) {
            max_i = 0;
        } else if (max_i > mapWidth[m]) {
            max_i = mapWidth[m];
        }
        if (min_j < 0) {
            min_j = 0;
        } else if (min_j > mapHeight[m]) {
            min_j = mapHeight[m];
        }
        if (max_j < 0) {
            max_j = 0;
        } else if (max_j > mapHeight[m]) {
            max_j = mapHeight[m];
        }
        int mapwidth = mapWidth[m];
        short[] map = mapData[m];
        for (int j = min_j; j < max_j; j++) {
            int start_i = j * mapwidth;
            for (int i = min_i; i < max_i; i++) {
                short s = map[start_i + i];
                if (s >= 0 && (s & 255) < maxTile) {
                    boolean mirror = (s & 256) != 0;
                    boolean flip = (s & 512) != 0;
                    int transform = 0;
                    if (mirror && flip) {
                        transform = 6;
                    }
                    if (mirror && !flip) {
                        transform = 1;
                    }
                    if (!mirror && flip) {
                        transform = 2;
                    }
                    int tile = s & 255;
                    int tileRow = tile / tilesPerRow;
                    int tileCol = tile % tilesPerRow;
                    int x = x1 + (realTileWidth * i);
                    int y = y1 + (realTileHeight * j);
                    fgolImage img = m == 0 ? imgTiles : imgTiles2;
                    g.drawRegion(img, tileCol * realTileWidth, tileRow * realTileHeight, realTileWidth, realTileHeight, transform, x, y);
                }
            }
        }
        if (m == 1 && min_i < 552 && max_i > 25 && min_j < 28 && max_j > 12) {
            if (min_i <= 25) {
                min_i = 25;
            }
            if (max_i >= 552) {
                max_i = 552;
            }
            if (min_j <= 12) {
                min_j = 12;
            }
            if (max_j >= 28) {
                max_j = 28;
            }
            int x2 = x1 + (realTileWidth * min_i);
            int y2 = y1 + (realTileHeight * min_j);
            int w2 = (max_i - min_i) * realTileWidth;
            int h2 = (max_j - min_j) * realTileHeight;
            int topAlpha = (min_j - 12) * 15;
            int bottomAlpha = topAlpha + ((max_j - min_j) * 15);
            g.setColor(-1);
            g.fillRectVertexColoured(x2, y2, w2, h2, topAlpha << 24, topAlpha << 24, bottomAlpha << 24, bottomAlpha << 24);
        }
    }

    public void drawTilesScaled(fgolGraphics g, int m, int scaledWidth, int scaledHeight) {
        int x0 = (((int) ((((long) mapXScale[m]) * ((long) m_x)) >> 16)) * scaledWidth) / realTileWidth;
        int y0 = (((int) ((((long) mapYScale[m]) * ((long) m_y)) >> 16)) * scaledHeight) / realTileHeight;
        int x1 = x0 + (BaseScreen.displayWidth >> 1);
        int y1 = y0 + (BaseScreen.displayHeight >> 1);
        if (m == 1) {
            y1 += (int) ((((long) realTileHeight) * ((long) cfpLayer1Offset)) >> 16);
        } else if (m == 2) {
            y1 += (int) ((((long) realTileHeight) * ((long) cfpLayer2Offset)) >> 16);
        }
        int tilesPerRow = tileSetWidth / realTileWidth;
        int tilesPerCol = tileSetHeight / realTileHeight;
        int maxTile = tilesPerRow * tilesPerCol;
        int min_j = (-y1) / scaledHeight;
        int min_i = (-x1) / scaledWidth;
        int max_j = (BaseScreen.displayHeight / scaledHeight) + min_j + 2;
        int max_i = (BaseScreen.displayWidth / scaledWidth) + min_i + 2;
        if (min_i < 0) {
            min_i = 0;
        } else if (min_i > mapWidth[m]) {
            min_i = mapWidth[m];
        }
        if (max_i < 0) {
            max_i = 0;
        } else if (max_i > mapWidth[m]) {
            max_i = mapWidth[m];
        }
        if (min_j < 0) {
            min_j = 0;
        } else if (min_j > mapHeight[m]) {
            min_j = mapHeight[m];
        }
        if (max_j < 0) {
            max_j = 0;
        } else if (max_j > mapHeight[m]) {
            max_j = mapHeight[m];
        }
        int mapwidth = mapWidth[m];
        short[] map = mapData[m];
        for (int j = min_j; j < max_j; j++) {
            int start_i = j * mapwidth;
            for (int i = min_i; i < max_i; i++) {
                short s = map[start_i + i];
                if (s >= 0 && (s & 255) < maxTile) {
                    boolean mirror = (s & 256) != 0;
                    boolean flip = (s & 512) != 0;
                    int transform = 0;
                    if (mirror && flip) {
                        transform = 6;
                    }
                    if (mirror && !flip) {
                        transform = 1;
                    }
                    if (!mirror && flip) {
                        transform = 2;
                    }
                    int tile = s & 255;
                    int tileRow = tile / tilesPerRow;
                    int tileCol = tile % tilesPerRow;
                    int x = x1 + (i * scaledWidth);
                    int y = y1 + (j * scaledHeight);
                    fgolImage img = m == 0 ? imgTiles : imgTiles2;
                    g.drawRegionStretched(img, tileCol * realTileWidth, tileRow * realTileHeight, realTileWidth, realTileHeight, transform, x, y, scaledWidth, scaledHeight);
                }
            }
        }
        if (m == 1 && min_i < 552 && max_i > 25 && min_j < 28 && max_j > 12) {
            if (min_i <= 25) {
                min_i = 25;
            }
            if (max_i >= 552) {
                max_i = 552;
            }
            if (min_j <= 12) {
                min_j = 12;
            }
            if (max_j >= 28) {
                max_j = 28;
            }
            int x2 = x1 + (min_i * scaledWidth);
            int y2 = y1 + (min_j * scaledHeight);
            int w = (max_i - min_i) * scaledWidth;
            int h = (max_j - min_j) * scaledHeight;
            int topAlpha = (min_j - 12) * 15;
            int bottomAlpha = topAlpha + ((max_j - min_j) * 15);
            g.setColor(-1);
            g.fillRectVertexColoured(x2, y2, w, h, topAlpha << 24, topAlpha << 24, bottomAlpha << 24, bottomAlpha << 24);
        }
    }

    public void process() {
        fpGameCameraScaleX = (int) ((((long) cfpScreenPixelsPerMetreX) * ((long) fpCameraZoomScale)) >> 16);
        fpGameCameraScaleY = (int) ((((long) cfpScreenPixelsPerMetreY) * ((long) fpCameraZoomScale)) >> 16);
        fpGameCameraInvScaleX = (int) ((((long) cfpMetresPerScreenPixelX) << 16) / ((long) fpCameraZoomScale));
        fpGameCameraInvScaleY = (int) ((((long) cfpMetresPerScreenPixelY) << 16) / ((long) fpCameraZoomScale));
        fpDisplayWidthMetres = BaseScreen.displayWidth * fpGameCameraInvScaleX;
        fpDisplayHeightMetres = BaseScreen.displayHeight * fpGameCameraInvScaleY;
        fpInvCameraZoomScale = (int) (4294967296L / ((long) fpCameraZoomScale));
        long mx = ((long) fpGameCameraX) * ((long) cfpScreenPixelsPerMetreX);
        long my = ((long) fpGameCameraY) * ((long) cfpScreenPixelsPerMetreY);
        m_x = (int) (mx < 0 ? (-mx) >> 32 : -(mx >> 32));
        m_y = (int) (my < 0 ? (-my) >> 32 : -(my >> 32));
        updateVisibleFloorHeights();
    }

    public void loadLevel(String filename) {
        InputStream inputstream = GameApp.openResourceAsStream(filename);
        DataInputStream datain = new DataInputStream(inputstream);
        try {
            mapCount = datain.readInt();
            mapXScale = new int[mapCount];
            mapYScale = new int[mapCount];
            mapWidth = new int[mapCount];
            mapHeight = new int[mapCount];
            totalLayerWidth = new int[mapCount];
            totalLayerHeight = new int[mapCount];
            mapData = new short[mapCount][];
            boundsMapCode = new short[mapCount][];
            for (int m = 0; m < mapCount; m++) {
                if (m == 0) {
                    strTileSet = datain.readUTF();
                } else {
                    strTileSet2 = datain.readUTF();
                }
                mapWidth[m] = datain.readInt();
                mapHeight[m] = datain.readInt();
                tileWidth = datain.readInt();
                tileHeight = datain.readInt();
                totalLayerWidth[m] = mapWidth[m] * tileWidth;
                totalLayerHeight[m] = mapHeight[m] * tileHeight;
                mapData[m] = new short[mapHeight[m] * mapWidth[m]];
                for (int j = 0; j < mapHeight[m]; j++) {
                    int i = 0;
                    while (i < mapWidth[m]) {
                        mapData[m][(mapWidth[m] * j) + i] = datain.readShort();
                        if (mapData[m][(mapWidth[m] * j) + i] == -275) {
                            short length = datain.readShort();
                            short value = datain.readShort();
                            for (int k = 0; k < length; k++) {
                                mapData[m][(mapWidth[m] * j) + i + k] = value;
                            }
                            i += length - 1;
                        }
                        i++;
                    }
                }
                boundsMapCode[m] = new short[mapHeight[m] * mapWidth[m]];
                for (int j2 = 0; j2 < mapHeight[m]; j2++) {
                    int i2 = 0;
                    while (i2 < mapWidth[m]) {
                        boundsMapCode[m][(mapWidth[m] * j2) + i2] = datain.readShort();
                        if (boundsMapCode[m][(mapWidth[m] * j2) + i2] == -275) {
                            short length2 = datain.readShort();
                            short value2 = datain.readShort();
                            for (int k2 = 0; k2 < length2; k2++) {
                                boundsMapCode[m][(mapWidth[m] * j2) + i2 + k2] = value2;
                            }
                            i2 += length2 - 1;
                        }
                        i2++;
                    }
                }
                if (m == 0) {
                    int tiles = datain.readInt();
                    tileCollisionData = new int[tiles * 4];
                    for (int i3 = 0; i3 < tiles; i3++) {
                        for (int k3 = 0; k3 < 4; k3++) {
                            tileCollisionData[(i3 * 4) + k3] = datain.readByte();
                        }
                    }
                    cCollisionLayers = datain.readInt();
                    mapFloorData = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, cCollisionLayers, mapWidth[0] * 4);
                    mapCeilingData = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, cCollisionLayers, mapWidth[0] * 4);
                    for (int l = 0; l < cCollisionLayers; l++) {
                        for (int x = 0; x < mapWidth[0] * 4; x++) {
                            mapFloorData[l][x] = datain.readInt();
                            mapCeilingData[l][x] = datain.readInt();
                        }
                    }
                    int layersUsedLength = datain.readInt();
                    layersUsedArray = new int[layersUsedLength];
                    for (int i4 = 0; i4 < layersUsedLength; i4++) {
                        layersUsedArray[i4] = datain.readInt();
                    }
                }
            }
            datain.close();
            if (imgTiles != null) {
                calcTilesetScale();
            }
        } catch (Exception e) {
        }
    }

    public void loadTileset() {
        if (imgTiles == null) {
            try {
                imgTiles = fgolImage.createImage(strTileSet);
                imgTiles.pointSampling = true;
                calcTilesetScale();
            } catch (Exception e) {
            }
            if (GameScreen.reducedBackgroundFX) {
                imgTiles2 = null;
                return;
            }
            try {
                if (mapCount > 1) {
                    imgTiles2 = fgolImage.createImage(strTileSet2);
                    imgTiles2.pointSampling = true;
                }
            } catch (Exception e2) {
            }
        }
    }

    public void calcTilesetScale() {
        try {
            tileSetWidth = imgTiles.getWidth();
            tileSetHeight = imgTiles.getHeight();
            realTileWidth = tileSetWidth / tilesPerTilesetRow;
            realTileHeight = realTileWidth;
            fp_tileScale = (int) ((((long) (realTileWidth << 16)) << 16) / ((long) (tileWidth << 16)));
            int screen_tile_width = BaseScreen.displayWidth / realTileWidth;
            int screen_tile_height = BaseScreen.displayHeight / realTileHeight;
            for (int m = 0; m < mapCount; m++) {
                if (mapWidth[0] - screen_tile_width != 0) {
                    mapXScale[m] = (int) ((((long) ((mapWidth[m] - screen_tile_width) << 16)) << 16) / ((long) ((mapWidth[0] - screen_tile_width) << 16)));
                } else {
                    mapXScale[m] = 65536;
                }
                if (mapHeight[0] - screen_tile_height != 0) {
                    mapYScale[m] = (int) ((((long) ((mapHeight[m] - screen_tile_height) << 16)) << 16) / ((long) ((mapHeight[0] - screen_tile_height) << 16)));
                } else {
                    mapYScale[m] = 65536;
                }
            }
            fpGameMapScaleX = (int) ((((long) mapXScale[0]) * 524288) >> 16);
            fpGameMapScaleY = (int) ((((long) mapYScale[0]) * 524288) >> 16);
            calcWorldMaxLimits();
        } catch (Exception e) {
        }
    }

    public void calcWorldMaxLimits() {
        tempPos[0] = totalLayerWidth[0];
        tempPos[1] = totalLayerHeight[0];
        mapToWorldSpace(tempPos, tempPos);
        fpWorldMaxX = tempPos[0];
        fpWorldMaxY = tempPos[1];
        tempPos[0] = totalLayerWidth[0] - BaseScreen.displayWidth;
        tempPos[1] = totalLayerHeight[0] - BaseScreen.displayHeight;
        mapToWorldSpace(tempPos, tempPos);
        fpWorldCameraMaxX = tempPos[0];
        fpWorldCameraMaxY = tempPos[1];
    }

    public void unloadTileset() {
        if (imgTiles != null) {
            imgTiles.deleteFromGraphicsMemory();
            imgTiles = null;
        }
        if (imgTiles2 != null) {
            imgTiles2.deleteFromGraphicsMemory();
            imgTiles2 = null;
        }
    }

    public boolean isSolidWorldSpace(int fpX, int fpY) {
        int x = fpX >> 13;
        int y = fpY >> 13;
        return isSolidMapSpace(x, y);
    }

    public boolean isSolidMapSpace(int mapx, int mapy) {
        if (mapx < 0 || mapy < 0) {
            return true;
        }
        int mapwidth = mapWidth[0];
        short[] map = mapData[0];
        int coll_x = (mapx - 16) >> 5;
        int tile_x = coll_x >> 2;
        int k = coll_x & 3;
        int tile_y = mapy >> 7;
        if (tile_x < 0 || tile_x >= mapwidth || tile_y >= mapHeight[0]) {
            return true;
        }
        short s = map[(tile_y * mapwidth) + tile_x];
        if (s != -1) {
            boolean mirror = (s & 256) != 0;
            int tile = s & 255;
            int index = mirror ? (tile * 4) + (3 - k) : (tile * 4) + k;
            int value = tileCollisionData[index];
            if (value > 112) {
                return true;
            }
        }
        return false;
    }

    public int getFloorLayer(int mapx, int mapy) {
        int i = 0;
        int x = (mapx - 16) >> 5;
        int i2 = ((mapx - 16) << 11) & 65535;
        if (x >= 0) {
            i = x > mapFloorData[0].length + (-1) ? mapFloorData[0].length - 1 : x;
        }
        int closest = -1;
        int dist = Integer.MAX_VALUE;
        int layers = layersUsedArray[i >> 6];
        for (int l = 0; l < layers; l++) {
            int d = mapFloorData[l][i] - mapy;
            if (mapFloorData[l][i] > 0) {
                if ((d < 0 ? -d : d) < dist) {
                    closest = l;
                    dist = d < 0 ? -d : d;
                }
            }
        }
        return closest;
    }

    public int getFloorWorldSpace(int fpX, int fpY) {
        int x = fpX >> 13;
        int y = fpY >> 13;
        int layer = getFloorLayer(x, y);
        int h = getFloorMapSpace(layer, x);
        if (h == 0) {
            return 0;
        }
        return h << 13;
    }

    public int getFloorMapSpace(int layer, int mapx) {
        int i;
        int j;
        if (layer == -1) {
            return 0;
        }
        int x = (mapx - 16) >> 5;
        int frac = ((mapx - 16) << 11) & 65535;
        int[] data = mapFloorData[layer];
        if (x < 0) {
            i = 0;
        } else {
            i = x > data.length + (-1) ? data.length - 1 : x;
        }
        if (x + 1 < 0) {
            j = 0;
        } else {
            j = x + 1 > data.length + (-1) ? data.length - 1 : x + 1;
        }
        if (data[i] == 0 || data[j] == 0) {
            return 0;
        }
        return FixedPoint.linearInterpolate(frac, data[i], data[j]);
    }

    public void getFloorNormalWorldSpace(int fpX, int fpY, int[] fp_norm) {
        int x = fpX >> 13;
        int y = fpY >> 13;
        int layer = getFloorLayer(x, y);
        getFloorNormalMapSpace(layer, x, fp_norm);
    }

    public void getFloorNormalMapSpace(int layer, int mapx, int[] fp_norm) {
        int i;
        int j;
        if (layer != -1) {
            int x = (mapx - 16) >> 5;
            int[] data = mapFloorData[layer];
            if (x < 0) {
                i = 0;
            } else {
                i = x > data.length + (-1) ? data.length - 1 : x;
            }
            if (x + 1 < 0) {
                j = 0;
            } else {
                j = x + 1 > data.length + (-1) ? data.length - 1 : x + 1;
            }
            if (data[i] != 0 && data[j] != 0) {
                fp_norm[0] = (data[j] - data[i]) << 16;
                fp_norm[1] = (-tileWidth) * 16384;
                VecMath.norm2d(fp_norm, fp_norm);
            }
        }
    }

    public int getCeilingLayer(int mapx, int mapy) {
        int i = 0;
        int x = (mapx - 16) >> 5;
        if (x >= 0) {
            i = x > mapCeilingData[0].length + (-1) ? mapCeilingData[0].length - 1 : x;
        }
        int closest = -1;
        int dist = Integer.MAX_VALUE;
        int layers = layersUsedArray[i >> 6];
        for (int l = 0; l < layers; l++) {
            int d = mapCeilingData[l][i] - mapy;
            if (mapCeilingData[l][i] > 0) {
                if ((d < 0 ? -d : d) < dist) {
                    closest = l;
                    dist = d < 0 ? -d : d;
                }
            }
        }
        return closest;
    }

    public int getCeilingWorldSpace(int fpX, int fpY) {
        int x = fpX >> 13;
        int y = fpY >> 13;
        int layer = getCeilingLayer(x, y);
        int h = getCeilingMapSpace(layer, x);
        if (h == 0) {
            return 0;
        }
        return h << 13;
    }

    public int getCeilingMapSpace(int layer, int mapx) {
        int i;
        int j;
        if (layer == -1) {
            return 0;
        }
        int x = (mapx - 16) >> 5;
        int frac = ((mapx - 16) << 11) & 65535;
        int[] data = mapCeilingData[layer];
        if (x < 0) {
            i = 0;
        } else {
            i = x > data.length + (-1) ? data.length - 1 : x;
        }
        if (x + 1 < 0) {
            j = 0;
        } else {
            j = x + 1 > data.length + (-1) ? data.length - 1 : x + 1;
        }
        if (data[i] == 0 || data[j] == 0) {
            return 0;
        }
        return FixedPoint.linearInterpolate(frac, data[i], data[j]);
    }

    public void getCeilingNormalWorldSpace(int fpX, int fpY, int[] fp_norm) {
        int x = fpX >> 13;
        int y = fpY >> 13;
        int layer = getCeilingLayer(x, y);
        getCeilingNormalMapSpace(layer, x, fp_norm);
    }

    public void getCeilingNormalMapSpace(int layer, int mapx, int[] fp_norm) {
        int i;
        int j;
        if (layer != -1) {
            int x = (mapx - 16) >> 5;
            int[] data = mapCeilingData[layer];
            if (x < 0) {
                i = 0;
            } else {
                i = x > data.length + (-1) ? data.length - 1 : x;
            }
            if (x + 1 < 0) {
                j = 0;
            } else {
                j = x + 1 > data.length + (-1) ? data.length - 1 : x + 1;
            }
            if (data[i] != 0 && data[j] != 0) {
                fp_norm[0] = -((data[j] - data[i]) << 16);
                fp_norm[1] = tileWidth * 16384;
                VecMath.norm2d(fp_norm, fp_norm);
            }
        }
    }

    public static int getLineLineIntersect(int[] vA2, int[] vAn2, int[] vB2, int[] vBn2) {
        int a = (int) ((((long) vAn2[0]) * ((long) (vB2[1] - vA2[1]))) >> 16);
        int b = (int) ((((long) vAn2[1]) * ((long) (vB2[0] - vA2[0]))) >> 16);
        int c = ((int) ((((long) vAn2[1]) * ((long) vBn2[0])) >> 16)) - ((int) ((((long) vAn2[0]) * ((long) vBn2[1])) >> 16));
        if (c != 0) {
            return (int) ((((long) (a - b)) << 16) / ((long) c));
        }
        return 0;
    }

    /* JADX WARN: Code duplicated, block: B:101:0x0511  */
    /* JADX WARN: Code duplicated, block: B:114:0x046b A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:86:0x04cb A[Catch: Exception -> 0x0483, TRY_ENTER, TryCatch #0 {Exception -> 0x0483, blocks: (B:3:0x0002, B:8:0x0013, B:12:0x0026, B:15:0x0069, B:17:0x0128, B:23:0x0137, B:26:0x0161, B:27:0x0169, B:29:0x0187, B:31:0x01a3, B:32:0x01b9, B:34:0x0223, B:50:0x0265, B:52:0x0270, B:55:0x02fc, B:57:0x0318, B:58:0x032e, B:60:0x0398, B:76:0x03da, B:78:0x03e5, B:79:0x046b, B:97:0x0501, B:99:0x0509, B:94:0x04e7, B:102:0x0513, B:86:0x04cb, B:88:0x04d3, B:80:0x0471, B:91:0x04dd), top: B:109:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:90:0x04db  */
    /* JADX WARN: Code duplicated, block: B:97:0x0501 A[Catch: Exception -> 0x0483, TryCatch #0 {Exception -> 0x0483, blocks: (B:3:0x0002, B:8:0x0013, B:12:0x0026, B:15:0x0069, B:17:0x0128, B:23:0x0137, B:26:0x0161, B:27:0x0169, B:29:0x0187, B:31:0x01a3, B:32:0x01b9, B:34:0x0223, B:50:0x0265, B:52:0x0270, B:55:0x02fc, B:57:0x0318, B:58:0x032e, B:60:0x0398, B:76:0x03da, B:78:0x03e5, B:79:0x046b, B:97:0x0501, B:99:0x0509, B:94:0x04e7, B:102:0x0513, B:86:0x04cb, B:88:0x04d3, B:80:0x0471, B:91:0x04dd), top: B:109:0x0002 }] */
    public boolean canMoveTo(int[] from, int[] to) {
        try {
            int x0 = from[0] >> 13;
            int y0 = from[1] >> 13;
            if (x0 < 0 || y0 < 0) {
                return true;
            }
            int x1 = to[0] >> 13;
            int y1 = to[1] >> 13;
            if (x1 < 0 || y1 < 0) {
                return true;
            }
            int cx0 = ((int) ((262144 * ((long) (x0 - (tileWidth / 8)))) / ((long) tileWidth))) >> 16;
            int cx1 = ((int) ((262144 * ((long) (x1 - (tileWidth / 8)))) / ((long) tileWidth))) >> 16;
            if (cx0 > cx1) {
                int tmp = cx0; // REPAIR R6: jadx dropped the temporary of this swap (smali: move v20, v5 / v5, v6 / v6, v20)
                cx0 = cx1;
                cx1 = tmp;
            }
            int y = y0;
            int dx = (tileWidth * 16384) + 65536;
            int dy = (y1 - y0) / ((cx1 - cx0) + 1);
            int max = mapCeilingData[0].length;
            int fp_mindist = Integer.MAX_VALUE;
            vA[0] = x0 << 16;
            vA[1] = y0 << 16;
            vAn[0] = (x1 - x0) << 16;
            vAn[1] = (y1 - y0) << 16;
            int len2 = VecMath.norm2d(vAn, vAn);
            boolean solid_collision = false;
            va[0] = (int) ((4 * ((long) vA[0])) / ((long) realTileWidth));
            va[1] = vA[1] / 24;
            van[0] = (int) ((4 * ((long) vAn[0])) / ((long) realTileWidth));
            van[1] = vAn[1] / 24;
            if (this.debugCanMoveTo) {
            }
            if (this.debugCanMoveTo) {
            }
            for (int i = cx0; i <= cx1 && i < max; i++) {
                int x = (int) (((((long) i) * ((long) tileWidth)) / 4) + ((long) (tileWidth / 8)));
                if (this.debugCanMoveTo) {
                }
                if (i == cx0) {
                    y -= ((x0 - x) * dy) / dx;
                }
                int f_layer = getFloorLayer(x + 1, y);
                int c_layer = getCeilingLayer(x + 1, y);
                if (c_layer != -1) {
                    int[] c_data = mapCeilingData[c_layer];
                    vB[0] = x << 16;
                    vB[1] = c_data[i] << 16;
                    if (c_data[i + 1] != 0) {
                        vBn[0] = dx;
                        vBn[1] = (c_data[i + 1] - c_data[i]) << 16;
                    } else {
                        vBn[0] = 0;
                        vBn[1] = 65536;
                    }
                    vb[0] = (int) ((4 * ((long) vB[0])) / ((long) realTileWidth));
                    vb[1] = vB[1] / 24;
                    vbn[0] = (int) ((4 * ((long) vBn[0])) / ((long) realTileWidth));
                    vbn[1] = vBn[1] / 24;
                    if (this.debugCanMoveTo) {
                    }
                    int len1 = VecMath.norm2d(vBn, vBn);
                    int t1 = getLineLineIntersect(vA, vAn, vB, vBn);
                    int t2 = getLineLineIntersect(vB, vBn, vA, vAn);
                    if (t1 < 0 || t1 > len1 || t2 < 0 || t2 > len2 || (t1 == 0 && t2 == 0)) {
                        if (this.debugCanMoveTo) {
                        }
                        if (this.debugCanMoveTo) {
                        }
                    } else if ((t2 < 0 ? -t2 : t2) < fp_mindist || solid_collision) {
                        fp_mindist = t2 < 0 ? -t2 : t2;
                        solid_collision = false;
                        if (this.debugCanMoveTo) {
                        }
                        collResultPosition[0] = vB[0] + ((int) ((((long) t1) * ((long) vBn[0])) >> 16));
                        collResultPosition[1] = vB[1] + ((int) ((((long) t1) * ((long) vBn[1])) >> 16));
                        collResultPosition[0] = collResultPosition[0] >> 16;
                        collResultPosition[1] = collResultPosition[1] >> 16;
                        getCeilingNormalMapSpace(c_layer, collResultPosition[0], collResultNormal);
                        mapToWorldSpace(collResultPosition, collResultPosition);
                    } else {
                        if (this.debugCanMoveTo) {
                        }
                        if (this.debugCanMoveTo) {
                        }
                    }
                } else if (this.debugCanMoveTo) {
                }
                if (f_layer != -1) {
                    int[] f_data = mapFloorData[f_layer];
                    vB[0] = x << 16;
                    vB[1] = f_data[i] << 16;
                    if (f_data[i + 1] != 0) {
                        vBn[0] = dx;
                        vBn[1] = (f_data[i + 1] - f_data[i]) << 16;
                    } else {
                        vBn[0] = 0;
                        vBn[1] = -65536;
                    }
                    vb[0] = (int) ((4 * ((long) vB[0])) / ((long) realTileWidth));
                    vb[1] = vB[1] / 24;
                    vbn[0] = (int) ((4 * ((long) vBn[0])) / ((long) realTileWidth));
                    vbn[1] = vBn[1] / 24;
                    if (this.debugCanMoveTo) {
                    }
                    int len3 = VecMath.norm2d(vBn, vBn);
                    int t3 = getLineLineIntersect(vA, vAn, vB, vBn);
                    int t4 = getLineLineIntersect(vB, vBn, vA, vAn);
                    if (t3 < 0 || t3 > len3 || t4 < 0 || t4 > len2 || (t3 == 0 && t4 == 0)) {
                        if (this.debugCanMoveTo) {
                        }
                        if (this.debugCanMoveTo) {
                        }
                    } else if ((t4 < 0 ? -t4 : t4) < fp_mindist || solid_collision) {
                        fp_mindist = t4 < 0 ? -t4 : t4;
                        solid_collision = false;
                        if (this.debugCanMoveTo) {
                        }
                        collResultPosition[0] = vB[0] + ((int) ((((long) t3) * ((long) vBn[0])) >> 16));
                        collResultPosition[1] = vB[1] + ((int) ((((long) t3) * ((long) vBn[1])) >> 16));
                        collResultPosition[0] = collResultPosition[0] >> 16;
                        collResultPosition[1] = collResultPosition[1] >> 16;
                        getFloorNormalMapSpace(f_layer, collResultPosition[0], collResultNormal);
                        mapToWorldSpace(collResultPosition, collResultPosition);
                    } else {
                        if (this.debugCanMoveTo) {
                        }
                        if (this.debugCanMoveTo) {
                        }
                    }
                } else if (this.debugCanMoveTo) {
                }
                y += dy;
            }
            return fp_mindist >= Integer.MAX_VALUE;
        } catch (Exception e) {
            collResultPosition[0] = from[0];
            collResultPosition[1] = from[1];
            collResultNormal[0] = from[0] - to[0];
            collResultNormal[1] = from[1] - to[1];
            VecMath.norm2d(collResultNormal, collResultNormal);
            return true;
        }
    }

    public boolean canMoveTo(int[] from, int[] to, int fp_halfwidth, int fp_halfheight) {
        int dx = to[0] - from[0];
        int dy = to[1] - from[1];
        int orderIndex = 0;
        if (dx < 0) {
            orderIndex = 0 | 1;
        }
        if (dy < 0) {
            orderIndex |= 2;
        }
        if (dx < 0) {
            dx = -dx;
        }
        if (dy < 0) {
            dy = -dy;
        }
        if (dx >= dy) {
            orderIndex |= 4;
        }
        int[] order = testOrder[orderIndex];
        for (int i = 0; i < 4; i++) {
            tempFrom[0] = from[0];
            tempFrom[1] = from[1];
            tempTo[0] = to[0];
            tempTo[1] = to[1];
            int j = order[i];
            switch (j) {
                case 0:
                    int[] iArr = tempFrom;
                    iArr[0] = iArr[0] - fp_halfwidth;
                    int[] iArr2 = tempTo;
                    iArr2[0] = iArr2[0] - fp_halfwidth;
                    break;
                case 1:
                    int[] iArr3 = tempFrom;
                    iArr3[0] = iArr3[0] + fp_halfwidth;
                    int[] iArr4 = tempTo;
                    iArr4[0] = iArr4[0] + fp_halfwidth;
                    break;
                case 2:
                    int[] iArr5 = tempFrom;
                    iArr5[1] = iArr5[1] - fp_halfheight;
                    int[] iArr6 = tempTo;
                    iArr6[1] = iArr6[1] - fp_halfheight;
                    break;
                case 3:
                    int[] iArr7 = tempFrom;
                    iArr7[1] = iArr7[1] + fp_halfheight;
                    int[] iArr8 = tempTo;
                    iArr8[1] = iArr8[1] + fp_halfheight;
                    break;
            }
            if (!canMoveTo(tempFrom, tempTo)) {
                return false;
            }
        }
        return true;
    }

    public boolean collTestPointWorldSpace(int x, int y, boolean checkTile) {
        int mx = x >> 13;
        int my = y >> 13;
        return collTestPointMapSpace(mx, my, checkTile);
    }

    public boolean collTestPointMapSpace(int x, int y, boolean checkTile) {
        int d;
        int d2;
        if (checkTile) {
            int tx = x >> 7;
            int ty = y >> 7;
            if (mapData[0][(mapWidth[0] * ty) + tx] < 0) {
                return false;
            }
        }
        int cx = (x - 16) >> 5;
        int frac = ((x - 16) << 11) & 65535;
        int floorAbove = 0;
        int floorBelow = 0;
        int ceilingAbove = 0;
        int ceilingBelow = 0;
        int layers = layersUsedArray[cx >> 6];
        for (int l = 0; l < layers; l++) {
            int d0 = mapFloorData[l][cx];
            int d1 = mapFloorData[l][cx + 1];
            if (d0 == 0 || d1 == 0) {
                d = 0;
            } else {
                d = d0 == d1 ? d0 : FixedPoint.linearInterpolate(frac, d0, d1);
            }
            if (d != 0) {
                if (d < y && d > floorAbove) {
                    floorAbove = d;
                } else if (d >= y && (d < floorBelow || floorBelow == 0)) {
                    floorBelow = d;
                }
            }
            int d3 = mapCeilingData[l][cx];
            int d4 = mapCeilingData[l][cx + 1];
            if (d3 == 0 || d4 == 0) {
                d2 = 0;
            } else {
                d2 = d3 == d4 ? d3 : FixedPoint.linearInterpolate(frac, d3, d4);
            }
            if (d2 != 0) {
                if (d2 < y && d2 > ceilingAbove) {
                    ceilingAbove = d2;
                } else if (d2 >= y && (d2 < ceilingBelow || ceilingBelow == 0)) {
                    ceilingBelow = d2;
                }
            }
        }
        if (floorAbove != 0 && ceilingAbove < floorAbove) {
            return true;
        }
        if (ceilingBelow != 0 && (floorBelow == 0 || floorBelow > ceilingBelow)) {
            return true;
        }
        return false;
    }

    public int getPointHeight(int[] data, int x) {
        int cx = (x - 16) >> 5;
        int frac = ((x - 16) << 11) & 65535;
        int d0 = data[cx];
        int d1 = data[cx + 1];
        if (d0 == 0 || d1 == 0) {
            return 0;
        }
        if (d0 == d1) {
            return d0;
        }
        int d = FixedPoint.linearInterpolate(frac, d0, d1);
        return d;
    }

    public boolean collTestAABB(CollRequest req, int minX, int minY, int maxX, int maxY, boolean checkTiles, boolean writeLayerCache) {
        int mx0;
        int mx1;
        int d0;
        int d1;
        int vd0;
        int vd1;
        int reqFlags = req.reqFlags;
        boolean booleanTest = (reqFlags & 255) == 0;
        if (writeLayerCache) {
            booleanTest = true;
        }
        req.inSolidSpace = false;
        if (writeLayerCache) {
            foundLayerNum = 0;
            foundLayerBits = 0;
        }
        int fx0 = 0;
        int fx1 = 0;
        if (checkTiles) {
            int tx0 = minX >> 20;
            int ty0 = minY >> 20;
            int tx1 = maxX >> 20;
            int ty1 = maxY >> 20;
            short[] tiles = mapData[0];
            int tileMapWidth = mapWidth[0];
            int idxY0 = ty0 * tileMapWidth;
            fx0 = tx1;
            fx1 = tx0;
            boolean empty = true;
            for (int tx = tx0; tx <= tx1; tx++) {
                int idx = tx + idxY0;
                for (int ty = ty0; ty <= ty1; ty++) {
                    if (tiles[idx] >= 0) {
                        if (fx0 >= tx) {
                            fx0 = tx;
                        }
                        if (fx1 <= tx) {
                            fx1 = tx;
                        }
                        empty = false;
                        break;
                    }
                    idx += tileMapWidth;
                }
            }
            if (empty) {
                return false;
            }
        }
        int mapMinX = minX >> 13;
        int mapMaxX = maxX >> 13;
        int mapMinY = minY >> 13;
        int mapMaxY = maxY >> 13;
        if (checkTiles) {
            mx0 = fx0 << 7;
            mx1 = (fx1 + 1) << 7;
            if (mx0 <= mapMinX) {
                mx0 = mapMinX;
            }
            if (mx1 >= mapMaxX) {
                mx1 = mapMaxX;
            }
        } else {
            mx0 = mapMinX;
            mx1 = mapMaxX;
        }
        int cx0 = (mx0 - 16) >> 5;
        int frac0 = ((mx0 - 16) << 11) & 65535;
        int cx1 = (mx1 - 16) >> 5;
        int frac1 = ((mx1 - 16) << 11) & 65535;
        int nlayers = 0;
        int idx0 = cx0 >> 6;
        int idx1 = cx1 >> 6;
        for (int i = idx0; i <= idx1; i++) {
            int l = layersUsedArray[i];
            if (nlayers <= l) {
                nlayers = l;
            }
        }
        boolean anyColl = false;
        int l2 = 0;
        while (l2 < nlayers * 2) {
            boolean thisColl = false;
            boolean isCeiling = l2 >= nlayers;
            int[] floorData = isCeiling ? mapCeilingData[l2 - nlayers] : mapFloorData[l2];
            int d00 = floorData[cx0];
            int d01 = floorData[cx0 + 1];
            if (d00 == 0 || d01 == 0) {
                d0 = 0;
            } else if (d00 == d01) {
                d0 = d00;
            } else {
                d0 = ((mapMaxY >= d00 || mapMaxY >= d01) && (mapMinY < d00 || mapMinY < d01)) ? FixedPoint.linearInterpolate(frac0, d00, d01) : d00;
            }
            int d10 = floorData[cx1];
            int d11 = floorData[cx1 + 1];
            if (d10 == 0 || d11 == 0) {
                d1 = 0;
            } else if (d10 == d11) {
                d1 = d10;
            } else {
                d1 = ((mapMaxY >= d10 || mapMaxY >= d11) && (mapMinY < d10 || mapMinY < d11)) ? FixedPoint.linearInterpolate(frac1, d10, d11) : d10;
            }
            if (d0 != 0 || d1 != 0) {
                boolean valid0 = d0 != 0;
                boolean valid1 = d1 != 0;
                boolean above0 = valid0 && mapMaxY < d0;
                boolean above1 = valid1 && mapMaxY < d1;
                boolean below0 = valid0 && mapMinY >= d0;
                boolean below1 = valid1 && mapMinY >= d1;
                boolean above = (above0 && above1) || (above0 && !valid1) || (!valid0 && above1);
                boolean below = (below0 && below1) || (below0 && !valid1) || (!valid0 && below1);
                if (0 == 0) {
                    if (above || below) {
                        for (int cx = cx0 + 1; cx <= cx1; cx++) {
                            int d = floorData[cx];
                            if (d != 0 && ((above && d < mapMaxY) || (below && d >= mapMinY))) {
                                thisColl = true;
                                if (booleanTest) {
                                    break;
                                }
                                int py = above ? mapMaxY : mapMinY;
                                addContactFromTilemapVertex(req.contacts[1], floorData, cx, (cx << 5) + 16, d, py, isCeiling);
                            }
                        }
                    } else {
                        thisColl = true;
                        if (!booleanTest) {
                            boolean isFloor = !isCeiling;
                            int vcx0 = (mapMinX - 16) >> 5;
                            int vfrac0 = ((mapMinX - 16) << 11) & 65535;
                            int vcx1 = (mapMaxX - 16) >> 5;
                            int vfrac1 = ((mapMaxX - 16) << 11) & 65535;
                            int vd00 = floorData[vcx0];
                            int vd01 = floorData[vcx0 + 1];
                            int vd10 = floorData[vcx1];
                            int vd11 = floorData[vcx1 + 1];
                            if (vd00 == 0 || vd01 == 0) {
                                vd0 = 0;
                            } else {
                                vd0 = vd00 == vd01 ? vd00 : FixedPoint.linearInterpolate(vfrac0, vd00, vd01);
                            }
                            if (vd10 == 0 || vd11 == 0) {
                                vd1 = 0;
                            } else {
                                vd1 = vd10 == vd11 ? vd10 : FixedPoint.linearInterpolate(vfrac1, vd10, vd11);
                            }
                            CollContact contact = req.contacts[0];
                            if (isFloor) {
                                if (vd0 != 0 && vd0 < mapMaxY) {
                                    addContactVertex(contact, mapMinX, mapMaxY, vcx0, vd0, vd00, vd01, false);
                                }
                                if (vd1 != 0 && vd1 < mapMaxY) {
                                    addContactVertex(contact, mapMaxX, mapMaxY, vcx1, vd1, vd10, vd11, false);
                                }
                            } else {
                                if (vd0 != 0 && vd0 > mapMinY) {
                                    addContactVertex(contact, mapMinX, mapMinY, vcx0, vd0, vd00, vd01, true);
                                }
                                if (vd1 != 0 && vd1 > mapMinY) {
                                    addContactVertex(contact, mapMaxX, mapMinY, vcx1, vd1, vd10, vd11, true);
                                }
                            }
                        }
                    }
                }
                if (thisColl) {
                    anyColl = true;
                    if (writeLayerCache) {
                        int layerIdx = l2 >= nlayers ? (l2 + 16) - nlayers : l2;
                        int lbit = 1 << layerIdx;
                        if ((foundLayerBits & lbit) == 0) {
                            int[] iArr = foundLayerCache;
                            int i2 = foundLayerNum;
                            foundLayerNum = i2 + 1;
                            iArr[i2] = layerIdx;
                            foundLayerBits |= lbit;
                        }
                    }
                }
            }
            l2++;
        }
        if (anyColl) {
            req.hit = true;
            if (!booleanTest) {
                req.updateWeightedContactDepth();
            }
            return true;
        }
        int mx = (mapMinX + mapMaxX) >> 1;
        int my = (mapMinY + mapMaxY) >> 1;
        if (collTestPointMapSpace(mx, my, false)) {
            req.hit = true;
            req.inSolidSpace = true;
            return true;
        }
        return false;
    }

    /* REPAIR R12: collTestCircle rebuilt from smali; a segment that passes the bounds test but has d2 > worldRadius2 now advances idxLayer (smali :cond_9 add-int/lit8 v18), jadx's 'continue' in the while loop skipped idxLayer++ and looped forever on the same layer. */
    public boolean collTestCircle(CollRequest req, int worldCentreX, int worldCentreY, int worldRadius) {
        int reqFlags = req.reqFlags;
        boolean booleanTest = (reqFlags & 255) == 0;
        int mapCentreX = worldCentreX >> 13;
        int mapCentreY = worldCentreY >> 13;
        int mapRadius = worldRadius >> 13;
        int i = mapRadius * mapRadius;
        int boundsx0 = worldCentreX - worldRadius;
        int boundsx1 = worldCentreX + worldRadius;
        int boundsy0 = worldCentreY - worldRadius;
        int boundsy1 = worldCentreY + worldRadius;
        int worldRadius2 = (int) ((((long) worldRadius) * ((long) worldRadius)) >> 16);
        int mx0 = mapCentreX - mapRadius;
        int mx1 = mapCentreX + mapRadius;
        int cx0 = (mx0 - 16) >> 5;
        int cx1 = ((mx1 - 16) >> 5) + 1;
        boolean coll = false;
        int firstLayer = foundLayerCache[0];
        for (int cx = cx0; cx <= cx1 - 1; cx++) {
            for (int idxLayer = 0; idxLayer < foundLayerNum; idxLayer++) {
                int l = idxLayer == 0 ? firstLayer : foundLayerCache[idxLayer];
                int[][] theFloorData = l >= 16 ? mapCeilingData : mapFloorData;
                int l2 = l & 15;
                int d0 = theFloorData[l2][cx];
                int d1 = theFloorData[l2][cx + 1];
                if (d0 != 0 && d1 != 0) {
                    int wx0 = ((cx << 5) + 16) << 13;
                    int wx1 = (((cx + 1) << 5) + 16) << 13;
                    int wy0 = d0 << 13;
                    int wy1 = d1 << 13;
                    int wymin = wy0 < wy1 ? wy0 : wy1;
                    int wymax = wy0 > wy1 ? wy0 : wy1;
                    if (boundsx0 <= wx1 && boundsx1 >= wx0 && boundsy0 <= wymax && boundsy1 >= wymin) {
                        tempPos[0] = wx0;
                        tempPos[1] = wy0;
                        tempPos2[0] = wx1;
                        tempPos2[1] = wy1;
                        tempPos4[0] = worldCentreX;
                        tempPos4[1] = worldCentreY;
                        int d2 = CollPrimitive.projectPointToLineSegment(tempPos3, tempPos, tempPos2, tempPos4);
                        if (d2 <= worldRadius2) {
                            coll = true;
                            if (booleanTest) {
                                break;
                            }
                            addContactFromCircleVsTilemap(req.contacts[0], tempPos4, worldRadius, tempPos3);
                        }
                    }
                }
            }
            if (booleanTest && coll) {
                break;
            }
        }
        if (coll) {
            req.hit = true;
            if (!booleanTest) {
                req.updateWeightedContactDepth();
            }
            return true;
        }
        if (collTestPointMapSpace(mapCentreX, mapCentreY, false)) {
            req.hit = true;
            req.inSolidSpace = true;
            return true;
        }
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:122:0x01b9  */
    /* JADX WARN: Code duplicated, block: B:125:0x01c1  */
    /* JADX WARN: Code duplicated, block: B:139:0x01e6  */
    /* JADX WARN: Code duplicated, block: B:142:0x01ee  */
    public boolean collTestTriangle(CollRequest req, int[] p0, int[] p1, int[] p2) {
        int d0;
        int d1;
        int d2;
        int top;
        int bottom;
        int reqFlags = req.reqFlags;
        boolean booleanTest = (reqFlags & 255) == 0;
        int p0x = p0[0] >> 13;
        int p0y = p0[1] >> 13;
        int p1x = p1[0] >> 13;
        int p1y = p1[1] >> 13;
        int p2x = p2[0] >> 13;
        int p2y = p2[1] >> 13;
        if (p0x > p1x) {
            int p0x2 = p0x ^ p1x;
            p1x ^= p0x2;
            p0x = p0x2 ^ p1x;
            int p0y2 = p0y ^ p1y;
            p1y ^= p0y2;
            p0y = p0y2 ^ p1y;
        }
        if (p1x > p2x) {
            int p1x2 = p1x ^ p2x;
            p2x ^= p1x2;
            p1x = p1x2 ^ p2x;
            int p1y2 = p1y ^ p2y;
            p2y ^= p1y2;
            p1y = p1y2 ^ p2y;
        }
        if (p0x > p1x) {
            int p0x3 = p0x ^ p1x;
            p1x ^= p0x3;
            p0x = p0x3 ^ p1x;
            int p0y3 = p0y ^ p1y;
            p1y ^= p0y3;
            p0y = p0y3 ^ p1y;
        }
        int cx0 = (p0x - 16) >> 5;
        int cx1 = (p1x - 16) >> 5;
        int cx2 = (p2x - 16) >> 5;
        int frac0 = ((p0x - 16) << 11) & 65535;
        int frac1 = ((p1x - 16) << 11) & 65535;
        int frac2 = ((p2x - 16) << 11) & 65535;
        boolean coll = false;
        for (int idxLayer = 0; idxLayer < foundLayerNum; idxLayer++) {
            int l = foundLayerCache[idxLayer];
            boolean isCeiling = l >= 16;
            int[][] theFloorData = isCeiling ? mapCeilingData : mapFloorData;
            int[] floorData = theFloorData[l & 15];
            int d00 = floorData[cx0];
            int d01 = floorData[cx0 + 1];
            if (d00 == 0 || d01 == 0) {
                d0 = 0;
            } else {
                d0 = d00 == d01 ? d00 : FixedPoint.linearInterpolate(frac0, d00, d01);
            }
            int d10 = floorData[cx1];
            int d11 = floorData[cx1 + 1];
            if (d10 == 0 || d11 == 0) {
                d1 = 0;
            } else {
                d1 = d10 == d11 ? d10 : FixedPoint.linearInterpolate(frac1, d10, d11);
            }
            int d20 = floorData[cx2];
            int d21 = floorData[cx2 + 1];
            if (d20 == 0 || d21 == 0) {
                d2 = 0;
            } else {
                d2 = d20 == d21 ? d20 : FixedPoint.linearInterpolate(frac2, d20, d21);
            }
            boolean above = (d0 != 0 && p0y < d0) || (d1 != 0 && p1y < d1) || (d2 != 0 && p2y < d2);
            boolean below = (d0 != 0 && p0y >= d0) || (d1 != 0 && p1y >= d1) || (d2 != 0 && p2y >= d2);
            boolean d0slopeUp = false;
            boolean d2slopeUp = false;
            if (d0 == 0) {
                for (int i = cx0; i <= cx2; i++) {
                    int d = floorData[i];
                    if (d != 0) {
                        int dn = floorData[i + 1];
                        if (dn != 0) {
                            boolean slopeUp = dn < d;
                            if (slopeUp) {
                                above = true;
                            } else {
                                below = true;
                            }
                            d0slopeUp = slopeUp;
                        }
                        d01 = d;
                        d00 = d;
                        d0 = d;
                        break;
                    }
                }
            }
            if (d2 == 0) {
                for (int i2 = cx2; i2 >= cx0; i2--) {
                    int d3 = floorData[i2];
                    if (d3 != 0) {
                        int dn2 = floorData[i2 - 1];
                        if (dn2 != 0) {
                            boolean slopeUp2 = dn2 < d3;
                            if (slopeUp2) {
                                above = true;
                            } else {
                                below = true;
                            }
                            d2slopeUp = slopeUp2;
                        }
                        d21 = d3;
                        d20 = d3;
                        d2 = d3;
                        break;
                    }
                }
            }
            if (above && below) {
                coll = true;
                if (!booleanTest) {
                    boolean checkBelow = !isCeiling;
                    CollContact contact = req.contacts[0];
                    if (d0 != 0) {
                        if ((p0y >= d0) == checkBelow) {
                            addContactVertex(contact, p0x, p0y, cx0, d0, d00, d01, isCeiling);
                        } else if (d0 == 0) {
                            addContactVertex(contact, p0x, p0y, cx0, d0, d00, d01, isCeiling);
                        }
                    } else if (d0 == 0 && d0slopeUp != checkBelow) {
                        addContactVertex(contact, p0x, p0y, cx0, d0, d00, d01, isCeiling);
                    }
                    if (d1 != 0) {
                        if ((p1y >= d1) == checkBelow) {
                            addContactVertex(contact, p1x, p1y, cx1, d1, d10, d11, isCeiling);
                        }
                    }
                    if (d2 != 0) {
                        if ((p2y >= d2) == checkBelow) {
                            addContactVertex(contact, p2x, p2y, cx2, d2, d20, d21, isCeiling);
                        } else if (d2 == 0) {
                            addContactVertex(contact, p2x, p2y, cx2, d2, d20, d21, isCeiling);
                        }
                    } else if (d2 == 0 && d2slopeUp != checkBelow) {
                        addContactVertex(contact, p2x, p2y, cx2, d2, d20, d21, isCeiling);
                    }
                    req.updateWeightedContactDepth();
                    break;
                }
                break;
            }
            int h = (((p2y - p0y) * (p1x - p0x)) / (p2x - p0x)) + p0y;
            boolean topPoint = h > p1y;
            cx0++;
            for (int cx = cx0; cx < cx2; cx++) {
                int d4 = floorData[cx];
                if (d4 != 0) {
                    int mx = (cx << 5) + 16;
                    if (topPoint) {
                        if (mx < p1x) {
                            top = (((p1x - mx) * (p0y - p1y)) / (p1x - p0x)) + p1y;
                        } else {
                            top = mx > p1x ? (((mx - p1x) * (p2y - p1y)) / (p2x - p1x)) + p1y : p1y;
                        }
                        bottom = (((mx - p0x) * (p2y - p0y)) / (p2x - p0x)) + p0y;
                    } else {
                        top = (((mx - p0x) * (p2y - p0y)) / (p2x - p0x)) + p0y;
                        bottom = mx < p1x ? (((p1x - mx) * (p0y - p1y)) / (p1x - p0x)) + p1y : mx > p1x ? (((mx - p1x) * (p2y - p1y)) / (p2x - p1x)) + p1y : p1y;
                    }
                    if ((d4 > top && below) || (d4 < bottom && above)) {
                        coll = true;
                        if (booleanTest) {
                            break;
                        }
                        addContactFromTilemapVertex(req.contacts[1], floorData, cx, mx, d4, above ? bottom : top, isCeiling);
                    }
                }
            }
        }
        if (coll) {
            req.hit = true;
            if (!booleanTest) {
                req.updateWeightedContactDepth();
            }
            return true;
        }
        if (collTestPointMapSpace(p0x, p0y, false)) {
            req.hit = true;
            req.inSolidSpace = true;
            return true;
        }
        return false;
    }

    public boolean collTestOBB(CollRequest req, CollPrimitive prim) {
        int wTopX;
        int wBottomX;
        int wLeftY;
        int wRightY;
        int dl;
        int dr;
        int dt;
        int db;
        int py;
        int py2;
        int reqFlags = req.reqFlags;
        boolean booleanTest = (reqFlags & 255) == 0;
        int ang = prim.ang;
        int fpSin = prim.fpSinAng;
        int fpCos = prim.fpCosAng;
        int wSin = (int) ((((long) prim.r0) * ((long) fpSin)) >> 16);
        int wCos = (int) ((((long) prim.r0) * ((long) fpCos)) >> 16);
        int hSin = (int) ((((long) prim.r1) * ((long) fpSin)) >> 16);
        int hCos = (int) ((((long) prim.r1) * ((long) fpCos)) >> 16);
        int wLeftX = prim.pmin[0];
        int wRightX = prim.pmax[0];
        int wTopY = prim.pmin[1];
        int wBottomY = prim.pmax[1];
        if (ang < 4194304) {
            wTopX = prim.p0[0] - (wCos - hSin);
            wBottomX = prim.p0[0] + (wCos - hSin);
            wLeftY = prim.p0[1] + (hCos - wSin);
            wRightY = prim.p0[1] - (hCos - wSin);
        } else if (ang < 8388608) {
            wTopX = prim.p0[0] - (wCos + hSin);
            wBottomX = prim.p0[0] + wCos + hSin;
            wLeftY = prim.p0[1] + hCos + wSin;
            wRightY = prim.p0[1] - (hCos + wSin);
        } else if (ang < 12582912) {
            wTopX = prim.p0[0] + (wCos - hSin);
            wBottomX = prim.p0[0] - (wCos - hSin);
            wLeftY = prim.p0[1] - (hCos - wSin);
            wRightY = prim.p0[1] + (hCos - wSin);
        } else {
            wTopX = prim.p0[0] + wCos + hSin;
            wBottomX = prim.p0[0] - (wCos + hSin);
            wLeftY = prim.p0[1] - (hCos + wSin);
            wRightY = prim.p0[1] + hCos + wSin;
        }
        int mLeftX = wLeftX >> 13;
        int mLeftY = wLeftY >> 13;
        int mRightX = wRightX >> 13;
        int mRightY = wRightY >> 13;
        int mTopX = wTopX >> 13;
        int mTopY = wTopY >> 13;
        int mBottomX = wBottomX >> 13;
        int mBottomY = wBottomY >> 13;
        int cxLeft = (mLeftX - 16) >> 5;
        int cxRight = (mRightX - 16) >> 5;
        int cxTop = (mTopX - 16) >> 5;
        int cxBottom = (mBottomX - 16) >> 5;
        int fracLeft = ((mLeftX - 16) << 11) & 65535;
        int fracRight = ((mRightX - 16) << 11) & 65535;
        int fracTop = ((mTopX - 16) << 11) & 65535;
        int fracBottom = ((mBottomX - 16) << 11) & 65535;
        boolean coll = false;
        for (int idxLayer = 0; idxLayer < foundLayerNum; idxLayer++) {
            int l = foundLayerCache[idxLayer];
            boolean isCeiling = l >= 16;
            int[][] theFloorData = isCeiling ? mapCeilingData : mapFloorData;
            int[] floorData = theFloorData[l & 15];
            int dl0 = floorData[cxLeft];
            int dl1 = floorData[cxLeft + 1];
            if (dl0 == 0 || dl1 == 0) {
                dl = 0;
            } else {
                dl = dl0 == dl1 ? dl0 : FixedPoint.linearInterpolate(fracLeft, dl0, dl1);
            }
            int dr0 = floorData[cxRight];
            int dr1 = floorData[cxRight + 1];
            if (dr0 == 0 || dr1 == 0) {
                dr = 0;
            } else {
                dr = dr0 == dr1 ? dr0 : FixedPoint.linearInterpolate(fracRight, dr0, dr1);
            }
            int dt0 = floorData[cxTop];
            int dt1 = floorData[cxTop + 1];
            if (dt0 == 0 || dt1 == 0) {
                dt = 0;
            } else {
                dt = dt0 == dt1 ? dt0 : FixedPoint.linearInterpolate(fracTop, dt0, dt1);
            }
            int db0 = floorData[cxBottom];
            int db1 = floorData[cxBottom + 1];
            if (db0 == 0 || db1 == 0) {
                db = 0;
            } else {
                db = db0 == db1 ? db0 : FixedPoint.linearInterpolate(fracBottom, db0, db1);
            }
            boolean above = (dl != 0 && mLeftY < dl) || (dr != 0 && mRightY < dr) || ((dt != 0 && mTopY < dt) || (db != 0 && mBottomY < db));
            boolean below = (dl != 0 && mLeftY >= dl) || (dr != 0 && mRightY >= dr) || ((dt != 0 && mTopY >= dt) || (db != 0 && mBottomY >= db));
            if ((dl == 0 || dr == 0 || dt == 0 || db == 0) && (dl != 0 || dr != 0 || dt != 0 || db != 0)) {
                above = true;
                below = true;
            }
            if (above && below) {
                coll = true;
                if (!booleanTest) {
                    boolean checkBelow = !isCeiling;
                    CollContact contact = req.contacts[0];
                    if (dl != 0) {
                        if ((mLeftY >= dl) == checkBelow) {
                            addContactVertex(contact, mLeftX, mLeftY, cxLeft, dl, dl0, dl1, isCeiling);
                        }
                    }
                    if (dr != 0) {
                        if ((mRightY >= dr) == checkBelow) {
                            addContactVertex(contact, mRightX, mRightY, cxRight, dr, dr0, dr1, isCeiling);
                        }
                    }
                    if (dt != 0) {
                        if ((mTopY >= dt) == checkBelow) {
                            addContactVertex(contact, mTopX, mTopY, cxTop, dt, dt0, dt1, isCeiling);
                        }
                    }
                    if (db == 0) {
                        break;
                    }
                    if ((mBottomY >= db) != checkBelow) {
                        break;
                    }
                    addContactVertex(contact, mBottomX, mBottomY, cxBottom, db, db0, db1, isCeiling);
                    break;
                }
                break;
            }
            cxLeft++;
            for (int cx = cxLeft; cx < cxRight; cx++) {
                int d = floorData[cx];
                if (d != 0) {
                    int mx = (cx << 5) + 16;
                    if (above) {
                        if (mx < mBottomX) {
                            py2 = (((mBottomX - mx) * (mLeftY - mBottomY)) / (mBottomX - mLeftX)) + mBottomY;
                        } else {
                            py2 = mx > mBottomX ? (((mx - mBottomX) * (mRightY - mBottomY)) / (mRightX - mBottomX)) + mBottomY : mBottomY;
                        }
                        if (d < py2) {
                            coll = true;
                            if (booleanTest) {
                                break;
                            }
                            addContactFromTilemapVertex(req.contacts[1], floorData, cx, mx, d, py2, isCeiling);
                        } else {
                            continue;
                        }
                    } else if (below) {
                        if (mx < mTopX) {
                            py = (((mTopX - mx) * (mLeftY - mTopY)) / (mTopX - mLeftX)) + mTopY;
                        } else {
                            py = mx > mTopX ? (((mx - mTopX) * (mRightY - mTopY)) / (mRightX - mTopX)) + mTopY : mTopY;
                        }
                        if (d > py) {
                            coll = true;
                            if (booleanTest) {
                                break;
                            }
                            addContactFromTilemapVertex(req.contacts[1], floorData, cx, mx, d, py, isCeiling);
                        } else {
                            continue;
                        }
                    } else {
                        continue;
                    }
                }
            }
        }
        if (coll) {
            req.hit = true;
            if (!booleanTest) {
                req.updateWeightedContactDepth();
            }
            return true;
        }
        int midx = prim.p0[0] >> 13;
        int midy = prim.p0[1] >> 13;
        if (collTestPointMapSpace(midx, midy, false)) {
            req.hit = true;
            req.inSolidSpace = true;
            return true;
        }
        return false;
    }

    public int projectPointToEdge(int[] out, int cx0, int d0, int d1, int[] p) {
        int mx0 = (cx0 << 5) + 16;
        int mx1 = ((cx0 + 1) << 5) + 16;
        tempPos3[0] = mx0 << 13;
        tempPos3[1] = d0 << 13;
        tempPos4[0] = mx1 << 13;
        tempPos4[1] = d1 << 13;
        return CollPrimitive.projectPointToLineSegment(out, tempPos3, tempPos4, p);
    }

    private void addContactVertex(CollContact c, int vx, int vy, int cx, int d, int d0, int d1, boolean isCeiling) {
        int n = c.numPoints;
        c.numPoints = n + 1;
        c.fpPointInside[n][0] = vx << 13;
        c.fpPointInside[n][1] = vy << 13;
        tempPos[0] = (d1 - d0) << 16;
        tempPos[1] = -2097152;
        VecMath.norm2d(tempPos, tempPos);
        int depth2 = projectPointToEdge(c.fpPointSurface[n], cx, d0, d1, c.fpPointInside[n]);
        c.fpDepth[n] = FixedPoint.sqrt_bits(depth2);
        if (c.deepest < 0 || c.fpDepth[n] > c.fpDepth[c.deepest]) {
            c.deepest = n;
            c.fpNormal[0] = tempPos[0];
            c.fpNormal[1] = tempPos[1];
            if (isCeiling) {
                c.fpNormal[0] = -c.fpNormal[0];
                c.fpNormal[1] = -c.fpNormal[1];
            }
        }
    }

    private void addContactFromTilemapVertex(CollContact c, int[] floorData, int cx, int mx, int my, int py, boolean isCeiling) {
        int depth = (py - my < 0 ? -(py - my) : py - my) << 13;
        if (c.numPoints == 0 || c.fpDepth[0] < depth) {
            c.numPoints = 1;
            c.fpPointInside[0][0] = mx << 13;
            c.fpPointInside[0][1] = my << 13;
            int d0 = floorData[cx];
            int d1 = floorData[cx + 1];
            if (d0 == 0 || d1 == 0) {
                int[] iArr = c.fpNormal;
                c.fpNormal[1] = 0;
                iArr[0] = 0;
            }
            c.fpNormal[0] = (d1 - d0) << 16;
            c.fpNormal[1] = -2097152;
            VecMath.norm2d(c.fpNormal, c.fpNormal);
            int d2 = floorData[cx - 1];
            if (d2 != 0) {
                tempPos[0] = (d0 - d2) << 16;
                tempPos[1] = -2097152;
                VecMath.norm2d(tempPos, tempPos);
                c.fpNormal[0] = c.fpNormal[0] + tempPos[0];
                c.fpNormal[1] = c.fpNormal[1] + tempPos[1];
                VecMath.norm2d(c.fpNormal, c.fpNormal);
                if (isCeiling) {
                    c.fpNormal[0] = -c.fpNormal[0];
                    c.fpNormal[1] = -c.fpNormal[1];
                }
            } else if (isCeiling) {
                c.fpNormal[0] = -c.fpNormal[0];
                c.fpNormal[1] = -c.fpNormal[1];
            }
            tempPos[0] = -c.fpNormal[0];
            tempPos[1] = -c.fpNormal[1];
            c.fpPointSurface[0][0] = c.fpPointInside[0][0] + ((int) ((((long) tempPos[0]) * ((long) depth)) >> 16));
            c.fpPointSurface[0][1] = c.fpPointInside[0][1] + ((int) ((((long) tempPos[1]) * ((long) depth)) >> 16));
            c.fpDepth[0] = depth;
            c.deepest = 0;
            c.fpNormal[0] = -c.fpNormal[0];
            c.fpNormal[1] = -c.fpNormal[1];
        }
    }

    private void addContactFromCircleVsTilemap(CollContact c, int[] worldCentre, int worldRadius, int[] worldContactPoint) {
        tempPos2[0] = worldContactPoint[0] - worldCentre[0];
        tempPos2[1] = worldContactPoint[1] - worldCentre[1];
        int depth = worldRadius - VecMath.norm2d(tempPos2, tempPos2);
        if (depth >= 0) {
            if (c.numPoints == 0 || c.fpDepth[0] < depth) {
                c.numPoints = 1;
                c.fpDepth[0] = depth;
                c.deepest = 0;
                c.fpNormal[0] = -tempPos2[0];
                c.fpNormal[1] = -tempPos2[1];
                c.fpPointSurface[0][0] = worldCentre[0] + ((int) ((((long) tempPos2[0]) * ((long) worldRadius)) >> 16));
                c.fpPointSurface[0][1] = worldCentre[1] + ((int) ((((long) tempPos2[1]) * ((long) worldRadius)) >> 16));
                c.fpPointInside[0][0] = worldContactPoint[0];
                c.fpPointInside[0][1] = worldContactPoint[1];
            }
        }
    }

    /* REPAIR R11: collTestRay rebuilt from smali; inner-loop rejects now advance l (jadx 'continue' skipped l++), closest-hit test is (closestCollDist2 == -1 || d2 < closestCollDist2) in the single collision block (jadx: negated / always-true duplicates). */
    public boolean collTestRay(CollRequest req, int startX, int startY, int endX, int endY) {
        int reqFlags = req.reqFlags;
        boolean reqBoolean = (reqFlags & 255) == 0;
        if (startX < 0 || endX < 0 || startX >= fpWorldMaxX || endX >= fpWorldMaxX || startY < 0 || endY < 0 || startY >= fpWorldMaxY || endY >= fpWorldMaxY) {
            return false;
        }
        int mx0 = startX >> 13;
        int my0 = startY >> 13;
        int mx1 = endX >> 13;
        int my1 = endY >> 13;
        int yMin = my0 < my1 ? my0 : my1;
        int yMax = my0 > my1 ? my0 : my1;
        int cx0 = (mx0 - 16) >> 5;
        int cx1 = (mx1 - 16) >> 5;
        int frac0 = ((mx0 - 16) << 11) & 65535;
        req.inSolidSpace = collTestPointMapSpace(mx0, my0, true);
        if (req.inSolidSpace && (65536 & reqFlags) != 0) {
            req.hit = true;
            req.fpHitPos[0] = startX;
            req.fpHitPos[1] = startY;
            int[] iArr = req.fpHitNormal;
            req.fpHitNormal[1] = 0;
            iArr[0] = 0;
            req.fpHitRayT = 0;
            return true;
        }
        int nlayers = 0;
        int idx0 = (cx0 < cx1 ? cx0 : cx1) >> 6;
        int idx1 = (cx0 > cx1 ? cx0 : cx1) >> 6;
        for (int i = idx0; i <= idx1; i++) {
            int l = layersUsedArray[i];
            if (nlayers <= l) {
                nlayers = l;
            }
        }
        int closestCollDist2 = -1;
        int tempCollX = 0;
        int tempCollY = 0;
        int tempCollLayer = -1;
        int tempTN = 0;
        int tempTD = 0;
        if (mx0 != mx1) {
            boolean scanLeftToRight = mx0 < mx1;
            int scanStep = scanLeftToRight ? 1 : -1;
            int layersAbove = 0;
            int layersBelow = 0;
            for (int l = 0; l < nlayers * 2; l++) {
                boolean isCeiling = l >= nlayers;
                int[] floorData = isCeiling ? mapCeilingData[l - nlayers] : mapFloorData[l];
                int layerBit = 1 << l;
                int d0 = floorData[cx0];
                int d1 = floorData[cx0 + 1];
                if (d0 != 0 && d1 != 0) {
                    if (d0 < my0 && d1 < my0) {
                        layersAbove |= layerBit;
                    } else if (d0 >= my0 && d1 >= my0) {
                        layersBelow |= layerBit;
                    } else if (FixedPoint.linearInterpolate(frac0, d0, d1) < my0) {
                        layersAbove |= layerBit;
                    } else {
                        layersBelow |= layerBit;
                    }
                }
            }
            int layersValid = layersAbove | layersBelow;
            if (!scanLeftToRight) {
                cx0++;
            }
            int cx = cx0;
            while ((cx < cx1) == scanLeftToRight || cx == cx1) {
                for (int l = 0; l < nlayers * 2; l++) {
                    boolean isCeiling = l >= nlayers;
                    int[] floorData = isCeiling ? mapCeilingData[l - nlayers] : mapFloorData[l];
                    int layerBit = 1 << l;
                    boolean valid = (layersValid & layerBit) != 0;
                    int d0 = floorData[cx];
                    int d1 = floorData[cx + scanStep];
                    if (d0 == 0 || d1 == 0) {
                        continue;
                    }
                    if (!valid) {
                        layersValid |= layerBit;
                        int mx = (cx << 5) + 16;
                        if (d0 >= yMax) {
                            layersBelow |= layerBit;
                        } else if (d0 < yMin || d0 < my0 + (((my1 - my0) * (mx - mx0)) / (mx1 - mx0))) {
                            layersAbove |= layerBit;
                        } else {
                            layersBelow |= layerBit;
                        }
                    }
                    if (!((d0 >= yMin || d1 >= yMin) && (d0 < yMax || d1 < yMax))) {
                        continue;
                    }
                    int mx2 = ((cx + scanStep) << 5) + 16;
                    int my = my0 + (((my1 - my0) * (mx2 - mx0)) / (mx1 - mx0));
                    int mx = (cx << 5) + 16;
                    if ((layersBelow & layerBit) != 0) {
                        if (d1 >= my) {
                            continue;
                        }
                    } else if (d1 < my) {
                        continue;
                    }
                    int rdx = mx1 - mx0;
                    int rdy = my1 - my0;
                    int mdx = scanLeftToRight ? 32 : -32;
                    int mdy = d1 - d0;
                    int tn = ((mx0 - mx) * mdy) + ((d0 - my0) * mdx);
                    int td = (mdx * rdy) - (mdy * rdx);
                    int ix = mx0 + ((rdx * tn) / td);
                    int iy = my0 + ((rdy * tn) / td);
                    int absTn = tn < 0 ? -tn : tn;
                    int absTd = td < 0 ? -td : td;
                    if (absTn > absTd) {
                        continue;
                    }
                    if (reqBoolean) {
                        req.hit = true;
                        return true;
                    }
                    int dx = ix - mx0;
                    int dy = iy - my0;
                    int d2 = (dx * dx) + (dy * dy);
                    if (closestCollDist2 == -1 || d2 < closestCollDist2) {
                        closestCollDist2 = d2;
                        tempCollX = ix << 13;
                        tempCollY = iy << 13;
                        tempCollLayer = l;
                        tempTN = tn;
                        tempTD = td;
                    }
                }
                if (closestCollDist2 != -1) {
                    int rayT = (tempTN << 16) / tempTD;
                    if (rayT >= req.fpHitRayT) {
                        return false;
                    }
                    req.fpHitRayT = rayT;
                    req.hit = true;
                    req.hitFloorLayer = tempCollLayer >= nlayers ? (tempCollLayer + 16) - nlayers : tempCollLayer;
                    req.fpHitPos[0] = tempCollX;
                    req.fpHitPos[1] = tempCollY;
                    if ((reqFlags & 2) != 0) {
                        boolean isCeiling = tempCollLayer >= nlayers;
                        int[] floorData = isCeiling ? mapCeilingData[tempCollLayer - nlayers] : mapFloorData[tempCollLayer];
                        int d0 = floorData[cx];
                        int d1 = floorData[cx + 1];
                        req.fpHitNormal[0] = (d1 - d0) << 16;
                        req.fpHitNormal[1] = -2097152;
                        VecMath.norm2d(req.fpHitNormal, req.fpHitNormal);
                        if (isCeiling) {
                            req.fpHitNormal[0] = -req.fpHitNormal[0];
                            req.fpHitNormal[1] = -req.fpHitNormal[1];
                        }
                        int mapx = tempCollX >> 13;
                        if ((cx << 5) + 16 == mapx) {
                            int d2 = floorData[cx - 1];
                            if (d2 != 0) {
                                tempPos[0] = (d0 - d2) << 16;
                                tempPos[1] = -2097152;
                                VecMath.norm2d(tempPos, tempPos);
                                if (isCeiling) {
                                    tempPos[0] = -tempPos[0];
                                    tempPos[1] = -tempPos[1];
                                }
                                if (tempPos[0] != req.fpHitNormal[0] || tempPos[1] != req.fpHitNormal[1]) {
                                    req.fpHitNormal[0] = req.fpHitNormal[0] + tempPos[0];
                                    req.fpHitNormal[1] = req.fpHitNormal[1] + tempPos[1];
                                    VecMath.norm2d(req.fpHitNormal, req.fpHitNormal);
                                }
                            }
                        }
                    }
                    return true;
                }
                cx += scanStep;
            }
            return false;
        }
        if (my0 == my1) {
            return false;
        }
        boolean scanDown = my0 < my1;
        int bestHeight = -1;
        for (int l = 0; l < nlayers * 2; l++) {
            boolean isCeiling = l >= nlayers;
            int[] floorData = isCeiling ? mapCeilingData[l - nlayers] : mapFloorData[l];
            int d0 = floorData[cx0];
            int d1 = floorData[cx0 + 1];
            if (d0 != 0 && d1 != 0 && ((d0 >= yMin || d1 >= yMin) && (d0 < yMax || d1 < yMax))) {
                int d = d0 == d1 ? d0 : FixedPoint.linearInterpolate(frac0, d0, d1);
                if (d >= yMin && d < yMax) {
                    if (reqBoolean) {
                        req.hit = true;
                        return true;
                    }
                    if (bestHeight == -1) {
                        bestHeight = d;
                        tempCollLayer = l;
                    } else if ((d < bestHeight) == scanDown) {
                        bestHeight = d;
                        tempCollLayer = l;
                    }
                }
            }
        }
        if (bestHeight == -1) {
            return false;
        }
        int rayT = ((bestHeight - my0) << 16) / (my1 - my0);
        if (rayT >= req.fpHitRayT) {
            return false;
        }
        req.fpHitRayT = rayT;
        req.hit = true;
        req.hitFloorLayer = tempCollLayer >= nlayers ? (tempCollLayer + 16) - nlayers : tempCollLayer;
        req.fpHitPos[0] = startX;
        req.fpHitPos[1] = bestHeight << 13;
        if ((reqFlags & 2) != 0) {
            boolean isCeiling = tempCollLayer >= nlayers;
            int[] floorData = isCeiling ? mapCeilingData[tempCollLayer - nlayers] : mapFloorData[tempCollLayer];
            int d0 = floorData[cx0];
            int d1 = floorData[cx0 + 1];
            req.fpHitNormal[0] = (d1 - d0) << 16;
            req.fpHitNormal[1] = -2097152;
            VecMath.norm2d(req.fpHitNormal, req.fpHitNormal);
            if (isCeiling) {
                req.fpHitNormal[0] = -req.fpHitNormal[0];
                req.fpHitNormal[1] = -req.fpHitNormal[1];
            }
            int mapx = mx0;
            if ((cx0 << 5) + 16 == mapx) {
                int d2 = floorData[cx0 - 1];
                if (d2 != 0) {
                    tempPos[0] = (d0 - d2) << 16;
                    tempPos[1] = -2097152;
                    VecMath.norm2d(tempPos, tempPos);
                    if (isCeiling) {
                        tempPos[0] = -tempPos[0];
                        tempPos[1] = -tempPos[1];
                    }
                    if (tempPos[0] != req.fpHitNormal[0] || tempPos[1] != req.fpHitNormal[1]) {
                        req.fpHitNormal[0] = req.fpHitNormal[0] + tempPos[0];
                        req.fpHitNormal[1] = req.fpHitNormal[1] + tempPos[1];
                        VecMath.norm2d(req.fpHitNormal, req.fpHitNormal);
                    }
                }
            }
        }
        return true;
    }

    public int getFloorGradientBetweenPoints(int layer, int fpWorldX0, int fpWorldX1) {
        int mx0 = fpWorldX0 >> 13;
        int mx1 = fpWorldX1 >> 13;
        int[] floorData = layer >= 16 ? mapCeilingData[layer - 16] : mapFloorData[layer];
        int h0 = getPointHeight(floorData, mx0);
        int h1 = getPointHeight(floorData, mx1);
        int dx = mx0 - mx1 < 0 ? -(mx0 - mx1) : mx0 - mx1;
        int fpGradient = ((h1 - h0) << 16) / dx;
        return fpGradient;
    }

    public static void worldToScreenPos(int[] out, int[] in) {
        int x = in[0] - fpGameCameraX;
        int y = in[1] - fpGameCameraY;
        int x2 = (int) ((((long) x) * ((long) fpGameCameraScaleX)) >> 16);
        int y2 = (int) ((((long) y) * ((long) fpGameCameraScaleY)) >> 16);
        out[0] = (x2 >> 16) + (BaseScreen.displayWidth >> 1);
        out[1] = (y2 >> 16) + (BaseScreen.displayHeight >> 1);
    }

    public static void worldToScreenPosFP(int[] out, int[] in) {
        int x = in[0] - fpGameCameraX;
        int y = in[1] - fpGameCameraY;
        int x2 = (int) ((((long) x) * ((long) fpGameCameraScaleX)) >> 16);
        int y2 = (int) ((((long) y) * ((long) fpGameCameraScaleY)) >> 16);
        out[0] = ((BaseScreen.displayWidth >> 1) << 16) + x2;
        out[1] = ((BaseScreen.displayHeight >> 1) << 16) + y2;
    }

    public static void screenToWorldPos(int[] out, int[] in) {
        int x = in[0] - (BaseScreen.displayWidth >> 1);
        int y = in[1] - (BaseScreen.displayHeight >> 1);
        out[0] = ((int) ((((long) (x << 16)) << 16) / ((long) fpGameCameraScaleX))) + fpGameCameraX;
        out[1] = ((int) ((((long) (y << 16)) << 16) / ((long) fpGameCameraScaleY))) + fpGameCameraY;
    }

    public static void worldToMapSpace(int[] out, int[] in) {
        out[0] = in[0] >> 13;
        out[1] = in[1] >> 13;
    }

    public static void mapToWorldSpace(int[] out, int[] in) {
        long x = ((long) in[0]) << 32;
        long y = ((long) in[1]) << 32;
        long x2 = x / ((long) fpGameMapScaleX);
        long y2 = y / ((long) fpGameMapScaleY);
        out[0] = (int) x2;
        out[1] = (int) y2;
    }

    public static void worldToScreenRect(int[] out, int[] in) {
        int x = in[0] - fpGameCameraX;
        int y = in[1] - fpGameCameraY;
        int x2 = (int) ((((long) x) * ((long) fpGameCameraScaleX)) >> 16);
        int y2 = (int) ((((long) y) * ((long) fpGameCameraScaleY)) >> 16);
        out[0] = (x2 >> 16) + (BaseScreen.displayWidth >> 1);
        out[1] = (y2 >> 16) + (BaseScreen.displayHeight >> 1);
        int w = in[2];
        int h = in[3];
        int w2 = (int) ((((long) w) * ((long) fpGameCameraScaleX)) >> 16);
        int h2 = (int) ((((long) h) * ((long) fpGameCameraScaleY)) >> 16);
        out[2] = w2 >> 16;
        out[3] = h2 >> 16;
    }

    public static void screenToWorldRect(int[] out, int[] in) {
        int x = in[0] - (BaseScreen.displayWidth >> 1);
        int y = in[1] - (BaseScreen.displayHeight >> 1);
        out[0] = ((int) ((((long) (x << 16)) << 16) / ((long) fpGameCameraScaleX))) + fpGameCameraX;
        out[1] = ((int) ((((long) (y << 16)) << 16) / ((long) fpGameCameraScaleY))) + fpGameCameraY;
        int w = in[2];
        int h = in[3];
        out[2] = (int) ((((long) (w << 16)) << 16) / ((long) fpGameCameraScaleX));
        out[3] = (int) ((((long) (h << 16)) << 16) / ((long) fpGameCameraScaleY));
    }

    public static void worldToScreenScale(int[] out, int[] in) {
        int w = in[0];
        int h = in[1];
        int w2 = (int) ((((long) w) * ((long) fpGameCameraScaleX)) >> 16);
        int h2 = (int) ((((long) h) * ((long) fpGameCameraScaleY)) >> 16);
        out[0] = w2 >> 16;
        out[1] = h2 >> 16;
    }

    public static void worldToTilePos(int[] out, int[] in) {
        out[0] = in[0] >> 20;
        out[1] = in[1] >> 20;
    }

    public static int worldToTileX(int worldX) {
        return worldX >> 20;
    }

    public static void tileToWorldPosTopLeft(int[] out, int[] in) {
        out[0] = in[0] << 20;
        out[1] = in[1] << 20;
    }

    public static void tileToWorldPosCentre(int[] out, int[] in) {
        out[0] = (in[0] << 20) + 524288;
        out[1] = (in[1] << 20) + 524288;
    }

    public static int tileCentreToWorldX(int tileX) {
        return (tileX << 20) + 524288;
    }

    public static int getMaterial(int[] pos) {
        int x = pos[0] >> 20;
        int last = mapMaterials.length - 1;
        if (x < 0) {
            x = 0;
        } else if (x > last) {
            x = last;
        }
        int mat = mapMaterials[x];
        int x2 = ((pos[0] >> 13) - 16) >> 5;
        int nlayers = layersUsedArray[x2 >> 6];
        if (nlayers > 1) {
            int highest = 0;
            TiledLevel tiledLevel = GameScreen.tiledLevel;
            for (int i = 0; i < nlayers; i++) {
                int h = mapFloorData[i][x2];
                if (h != 0 && (h < highest || highest == 0)) {
                    highest = h;
                }
            }
            if (highest != 0) {
                int wh = highest << 13;
                if (pos[1] >= 65536 + wh) {
                    return 8;
                }
                return mat;
            }
            return mat;
        }
        return mat;
    }

    public int getMapTile(int m, int x, int y) {
        if (x < 0 || y < 0 || x >= mapWidth[m] || y >= mapHeight[m]) {
            return -1;
        }
        return mapData[m][(mapWidth[m] * y) + x];
    }

    public int getMapCode(int m, int x, int y) {
        if (x < 0 || y < 0 || x >= mapWidth[m] || y >= mapHeight[m]) {
            return -1;
        }
        return boundsMapCode[m][(mapWidth[m] * y) + x];
    }

    public void createSpawners() {
        GameLogic gameLogic = GameScreen.game;
        SpawnerManager spawnerManager = GameLogic.spawnerManager;
        spawnerManager.resetLevel();
        World.instance.resetLevel();
        scanMaterials();
        for (int i = 0; i < 5; i++) {
            numStartPointsInArea[i] = 0;
        }
        for (int j = mapHeight[0] - 1; j >= 0; j--) {
            for (int i2 = 0; i2 < mapWidth[0]; i2++) {
                short s = boundsMapCode[0][(mapWidth[0] * j) + i2];
                if (s != 0) {
                    int px = ((realTileWidth * i2) + (realTileWidth >> 1)) * cfpMetresPerScreenPixelX;
                    int py = ((realTileHeight * j) + (realTileHeight >> 1)) * cfpMetresPerScreenPixelY;
                    if (s >= 249) {
                        for (int k = 0; k < 5; k++) {
                            if (s == cStartPointCodes[k]) {
                                int n = numStartPointsInArea[k];
                                int[] iArr = numStartPointsInArea;
                                iArr[k] = iArr[k] + 1;
                                startPoints[k][n][0] = px;
                                startPoints[k][n][1] = py;
                                break;
                            }
                        }
                    } else if (s < 240) {
                        if (s >= 128 && s <= 166) {
                            if (!GameScreen.reducedBackgroundFX) {
                                GameLogic.parallaxObjects.AddObject(s - 128, px, py);
                            }
                        } else if (s >= 167 && s <= 194) {
                            int area = (s - 167) / 2;
                            boolean bottomRight = (s + (-167)) % 2 == 1;
                            if (!bottomRight) {
                                MissionManager.get().cfpAreasTopLeftBottomRight[area][0] = px;
                                MissionManager.get().cfpAreasTopLeftBottomRight[area][1] = py;
                            } else {
                                MissionManager.get().cfpAreasTopLeftBottomRight[area][2] = px;
                                MissionManager.get().cfpAreasTopLeftBottomRight[area][3] = py;
                            }
                        } else if (s >= 211 && s <= 219) {
                            int index = (s - 211) / 3;
                            int pt = (s - 211) % 3;
                            if (index < SpawnerManager.arrayDeathSpawns.length) {
                                SpawnerManager.arrayDeathSpawns[index][pt][0] = px;
                                SpawnerManager.arrayDeathSpawns[index][pt][1] = py;
                            }
                        } else {
                            spawnerManager.addSpawner(s, px, py);
                        }
                    }
                }
            }
        }
        spawnerManager.initRoads();
        scanSafeSpawnAreas();
    }

    public void scanMaterials() {
        int w = mapWidth[0];
        int h = mapHeight[0];
        mapMaterials = new int[w];
        int current = 0;
        for (int i = 0; i < w; i++) {
            for (int j = 0; j < h; j++) {
                short s = boundsMapCode[0][(j * w) + i];
                if (s >= 240 && s < 249) {
                    current = s - 240;
                }
            }
            mapMaterials[i] = current;
        }
    }

    public void scanSafeSpawnAreas() {
        int w = mapWidth[0];
        mapSafeSpawnMin = new int[w];
        mapSafeSpawnMax = new int[w];
        for (int i = 0; i < w; i++) {
            mapSafeSpawnMin[i] = -1;
            mapSafeSpawnMax[i] = -1;
        }
        mapSafeSpawnMin[0] = 0;
        mapSafeSpawnMax[w - 1] = fpWorldMaxX;
        GameLogic gameLogic = GameScreen.game;
        GameLogic.spawnerManager.scanSafeSpawnAreas();
    }

    public static int getWorldTileSize() {
        return 1048576;
    }

    public static int getSafeSpawnLeft(int worldX) {
        int tx = worldX >> 20;
        if (tx < 0) {
            tx = 0;
        } else if (tx > mapSafeSpawnMin.length - 1) {
            tx = mapSafeSpawnMin.length - 1;
        }
        return mapSafeSpawnMin[tx];
    }

    public static int getSafeSpawnRight(int worldX) {
        int tx = worldX >> 20;
        if (tx < 0) {
            tx = 0;
        } else if (tx > mapSafeSpawnMax.length - 1) {
            tx = mapSafeSpawnMax.length - 1;
        }
        return mapSafeSpawnMax[tx];
    }

    public void updateVisibleFloorHeights() {
        int worldX0 = fpGameCameraX - (fpDisplayWidthMetres >> 1);
        int worldX1 = worldX0 + fpDisplayWidthMetres;
        int x0 = worldX0 >> 13;
        int x1 = worldX1 >> 13;
        int w = fpWorldMaxX;
        if (x0 < 0) {
            x0 = 0;
        } else if (x0 > w) {
            x0 = w;
        }
        if (x1 < 0) {
            x1 = 0;
        } else if (x1 > w) {
            x1 = w;
        }
        int cx0 = (x0 - 16) >> 5;
        int cx1 = (x1 - 16) >> 5;
        int highest = 0;
        int lowest = 0;
        for (int cx = cx0; cx <= cx1; cx++) {
            int layers = layersUsedArray[cx >> 6];
            for (int l = 0; l < layers; l++) {
                int d = mapFloorData[l][cx];
                if (d != 0) {
                    if (highest == 0 || d > highest) {
                        highest = d;
                    }
                    if (lowest == 0 || d < lowest) {
                        lowest = d;
                    }
                }
            }
        }
        fpHighestVisibleFloor = lowest << 13;
        fpLowestVisibleFloor = highest << 13;
    }
}
