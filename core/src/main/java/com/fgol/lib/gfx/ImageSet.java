package com.fgol.lib.gfx;

import com.fgol.platform.graphics.fgolImage;
import com.fgol.platform.system.Host;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ImageSet {
    public static final byte cFlagContainsOffsets = 2;
    public static final byte cFlagContainsSlicedImages = 4;
    public static final byte cFlagIsAFont = 1;
    public static final byte cRecordFlagSliceIndex = 4;
    public static final byte cRecordFlagXCropped = 1;
    public static final byte cRecordFlagYCropped = 2;
    private static String imagesetname;
    public static String sCharacters;
    public byte flags;
    private Hashtable hashImageSeqCache = new Hashtable();
    private String[] source_is_anim = null;
    private static fgolImage imagesetimage = null;
    private static Vector vecImagesets = new Vector();
    public static int totalVideoMemoryUsed = 0;

    public ImageSet(String fileName, boolean loadImages) {
        sCharacters = "";
        InputStream inputstream = Host.openResourceAsStream(fileName + ".idx");
        vecImagesets.addElement(this);
        if (inputstream != null) {
            loadImageSetBinary(fileName, inputstream, loadImages);
        }
        Host.gc();
    }

    private void loadImageSetBinary(String fileName, InputStream inputstream, boolean loadImages) {
        String texName;
        int w;
        int h;
        DataInputStream reader = new DataInputStream(inputstream);
        int dot = fileName.indexOf(".");
        String nameImageSet = fileName.substring(1, dot);
        try {
            reader.readShort();
            this.flags = reader.readByte();
            int files = reader.readShort();
            int entries = reader.readShort();
            int entry = 0;
            while (entry < entries) {
                int frames = reader.readShort();
                String labelName = reader.readUTF();
                ImageSequence imageSeq = new ImageSequence();
                this.hashImageSeqCache.put(labelName, imageSeq);
                imageSeq.setup(this.flags, frames, files);
                for (int i = 0; i < frames; i++) {
                    byte sequenceFlags = reader.readByte();
                    int frameIndex = reader.readByte();
                    short charCode = -1;
                    if (frameIndex > 9) {
                        texName = nameImageSet + "_" + frameIndex + ".png";
                    } else {
                        texName = nameImageSet + "_0" + frameIndex + ".png";
                    }
                    imageSeq.addImageIfNew(texName);
                    if (imageSeq.imageIndex != null) {
                        imageSeq.imageIndex[i] = (byte) imageSeq.getImageIndex(texName);
                    }
                    int x = 0;
                    int y = 0;
                    if ((sequenceFlags & 4) != 0) {
                        w = reader.readByte();
                        h = reader.readByte();
                        for (int j = 0; j < 3; j++) {
                            reader.readShort();
                        }
                    } else {
                        x = reader.readShort();
                        y = reader.readShort();
                        w = reader.readShort();
                        h = reader.readShort();
                    }
                    int offsetx = 0;
                    int offsety = 0;
                    int offsetw = 0;
                    int offseth = 0;
                    if ((sequenceFlags & 1) != 0) {
                        offsetx = reader.readShort();
                        offsetw = reader.readShort();
                    }
                    if ((sequenceFlags & 2) != 0) {
                        offsety = reader.readShort();
                        offseth = reader.readShort();
                    }
                    if ((this.flags & 1) != 0) {
                        charCode = reader.readShort();
                    }
                    imageSeq.setRect(i, x, y, w, h, offsetx, offsety, offsetw, offseth);
                    if (loadImages) {
                        loadImage(imageSeq, i);
                    }
                    if ((this.flags & 1) != 0) {
                        sCharacters += ((char) charCode);
                    }
                    entry++;
                }
            }
            if ((this.flags & 4) != 0) {
                int entries2 = reader.readShort();
                int entry2 = 0;
                while (entry2 < entries2) {
                    int frames2 = reader.readShort();
                    String labelName2 = reader.readUTF();
                    ImageSequence imageSeq2 = new ImageSequence();
                    this.hashImageSeqCache.put(labelName2, imageSeq2);
                    imageSeq2.setup((byte) 0, frames2, 1);
                    for (int i2 = 0; i2 < frames2; i2++) {
                        int x2 = reader.readShort();
                        int y2 = reader.readShort();
                        int w2 = reader.readShort();
                        int h2 = reader.readShort();
                        imageSeq2.setRect(i2, x2, y2, w2, h2, 0, 0, 0, 0);
                        entry2++;
                    }
                }
            }
            reader.close();
        } catch (IOException e) {
        }
    }

    public void destruct() {
        vecImagesets.removeElement(this);
    }

    public int getNumFrames(String sequenceName) {
        ImageSequence imageSeq = (ImageSequence) this.hashImageSeqCache.get(sequenceName);
        if (imageSeq == null) {
            return -1;
        }
        return imageSeq.numFrames;
    }

    public static fgolImage loadImage(String filename) {
        fgolImage image = findImageGlobal(filename);
        if (image != null) {
            return image;
        }
        Host.gc();
        return fgolImage.createImage(filename);
    }

    public ImageSequence getImageSequence(String sequenceName) {
        return (ImageSequence) this.hashImageSeqCache.get(sequenceName);
    }

    public static fgolImage makeImage(String imageset, ClipRect clip) {
        fgolImage imagesetImage = getImageSet(imageset);
        if (imagesetImage != null) {
            int width = (clip.x0 + clip.w < imagesetImage.getWidth() ? clip.x0 + clip.w : imagesetImage.getWidth()) - clip.x0;
            int height = (clip.y0 + clip.h < imagesetImage.getHeight() ? clip.y0 + clip.h : imagesetImage.getHeight()) - clip.y0;
            return fgolImage.createImage(imagesetImage, clip.x0, clip.y0, width, height, 0);
        }
        return null;
    }

    private String getSequenceName(String line) {
        try {
            int start = line.indexOf(47);
            int end = line.indexOf(95, start);
            String ret = new String(line.substring(start + 1, end));
            return ret;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    private String getImageSetName(String line) {
        int end = line.indexOf(47, 0);
        return new String(line.substring(0, end));
    }

    public static fgolImage getImageSet(String name) {
        if (imagesetimage == null || imagesetname.compareTo(name) != 0) {
            imagesetimage = null;
            imagesetimage = loadImage("/" + name);
            imagesetname = name;
        }
        return imagesetimage;
    }

    public static void loadImage(ImageSequence imageSeq, int i) {
        int index = imageSeq.imageIndex != null ? imageSeq.imageIndex[i] : 0;
        if (imageSeq.imageFrame[index] == null) {
            String filename = (String) imageSeq.vecImageFilenames.elementAt(index);
            imageSeq.imageFrame[index] = getImageSet(filename);
        }
    }

    public void unloadImages() {
        Enumeration seqs = this.hashImageSeqCache.elements();
        while (seqs.hasMoreElements()) {
            ImageSequence seq = (ImageSequence) seqs.nextElement();
            seq.unload();
        }
    }

    public void reloadImages() {
        Enumeration seqs = this.hashImageSeqCache.elements();
        while (seqs.hasMoreElements()) {
            ImageSequence seq = (ImageSequence) seqs.nextElement();
            seq.reload();
        }
    }

    public static fgolImage findImageGlobal(String filename) {
        for (int i = 0; i < vecImagesets.size(); i++) {
            fgolImage image = ((ImageSet) vecImagesets.elementAt(i)).findImage(filename);
            if (image != null) {
                return image;
            }
        }
        return null;
    }

    public fgolImage findImage(String filename) {
        Enumeration seqs = this.hashImageSeqCache.elements();
        while (seqs.hasMoreElements()) {
            ImageSequence seq = (ImageSequence) seqs.nextElement();
            for (int i = 0; i < seq.vecImageFilenames.size(); i++) {
                String str = (String) seq.vecImageFilenames.elementAt(i);
                if (seq.imageFrame[i] != null && filename.equals("/" + str)) {
                    return seq.imageFrame[i];
                }
            }
        }
        return null;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void printResidentImages() {
      Enumeration var4 = this.hashImageSeqCache.elements();
      Hashtable var3 = new Hashtable();

      while (var4.hasMoreElements()) {
         ImageSequence var2 = (ImageSequence)var4.nextElement();

         for (int var1 = 0; var1 < var2.vecImageFilenames.size(); var1++) {
            if (var2.imageFrame[var1] != null) {
               var3.put(var2.imageFrame[var1], var2.vecImageFilenames.elementAt(var1));
            }
         }
      }

      Enumeration var7 = var3.elements();
      var4 = var3.keys();

      while (var7.hasMoreElements()) {
         String var8 = (String)var7.nextElement();
         int var5 = ((fgolImage)var4.nextElement()).vramFootprint;
         totalVideoMemoryUsed += var5;
         var5 /= 1024;
      }
   }

    public static void printResidentImagesGlobal() {
        totalVideoMemoryUsed = 0;
        for (int i = 0; i < vecImagesets.size(); i++) {
            ImageSet is = (ImageSet) vecImagesets.elementAt(i);
            is.printResidentImages();
        }
        int i2 = totalVideoMemoryUsed / 1024;
    }
}
