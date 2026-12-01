package com.fgol.lib.util;

import com.fgol.platform.system.Host;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class CSVLoader {
    public static final byte cTypeByte = 2;
    public static final byte cTypeDouble = 7;
    public static final byte cTypeFloat = 6;
    public static final byte cTypeInteger = 4;
    public static final byte cTypeLong = 5;
    public static final byte cTypeShort = 3;
    public static final byte cTypeString = 1;
    public static final byte cTypeUnknown = 0;

    public static String[] loadCSV(String filename, Vector outColumns) {
        try {
            InputStream inputstream = Host.openResourceAsStream(filename);
            DataInputStream datain = new DataInputStream(inputstream);
            int i = datain.readShort();
            int i2 = datain.readShort();
            String[] strHeadings = new String[i];
            byte[] dataType = new byte[i];
            for (int i3 = 0; i3 < i; i3++) {
                strHeadings[i3] = datain.readUTF();
                dataType[i3] = datain.readByte();
                switch (dataType[i3]) {
                    case 1:
                        String[] str_array = new String[i2];
                        outColumns.addElement(str_array);
                        break;
                    case 2:
                        byte[] byte_array = new byte[i2];
                        outColumns.addElement(byte_array);
                        break;
                    case 3:
                        short[] short_array = new short[i2];
                        outColumns.addElement(short_array);
                        break;
                    default:
                        throw new Exception("Error - unknown datatype in binary CSV file: " + ((int) dataType[i3]));
                }
            }
            for (int i4 = 0; i4 < i; i4++) {
                switch (dataType[i4]) {
                    case 1:
                        String[] str_array2 = (String[]) outColumns.elementAt(i4);
                        for (int j = 0; j < i2; j++) {
                            str_array2[j] = datain.readUTF();
                        }
                        break;
                    case 2:
                        byte[] byte_array2 = (byte[]) outColumns.elementAt(i4);
                        for (int j2 = 0; j2 < i2; j2++) {
                            byte_array2[j2] = datain.readByte();
                        }
                        break;
                    case 3:
                        short[] short_array2 = (short[]) outColumns.elementAt(i4);
                        for (int j3 = 0; j3 < i2; j3++) {
                            short_array2[j3] = datain.readShort();
                        }
                        break;
                    default:
                        throw new Exception("Error - unknown datatype in binary CSV file: " + ((int) dataType[i4]));
                }
            }
            return strHeadings;
        } catch (Exception e) {
            return null;
        }
    }

    public static byte[] getCSVByteArray(Vector columns, int column) {
        return (byte[]) columns.elementAt(column);
    }

    public static short[] getCSVShortArray(Vector columns, int column) {
        return (short[]) columns.elementAt(column);
    }

    public static String[] getCSVStringArray(Vector columns, int column) {
        return (String[]) columns.elementAt(column);
    }
}
