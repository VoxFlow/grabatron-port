package com.fgol.lib.util;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class Rand {
    static final int MASK = 1020;
    static final int SIZE = 256;
    static final int SIZEL = 8;
    private int a;
    private int b;
    private int c;
    int count;
    private int[] mem;
    int[] rsl;

    public Rand() {
        this.mem = new int[256];
        this.rsl = new int[256];
        Init(false);
    }

    public Rand(int[] seed) {
        this.mem = new int[256];
        this.rsl = new int[256];
        for (int i = 0; i < seed.length; i++) {
            this.rsl[i] = seed[i];
        }
        Init(true);
    }

    public void setSeed(int seed) {
        for (int i = 0; i < 256; i++) {
            this.rsl[i] = (seed * i) ^ seed;
        }
        Init(true);
    }

    public final void Isaac() {
        int i = this.b;
        int i2 = this.c + 1;
        this.c = i2;
        this.b = i + i2;
        int j = 128;
        int i3 = 0;
        while (i3 < 128) {
            int x = this.mem[i3];
            this.a ^= this.a << 13;
            int j2 = j + 1;
            this.a += this.mem[j];
            int[] iArr = this.mem;
            int y = this.mem[(x & 1020) >> 2] + this.a + this.b;
            iArr[i3] = y;
            int[] iArr2 = this.rsl;
            int i4 = i3 + 1;
            int i5 = this.mem[((y >> 8) & 1020) >> 2] + x;
            this.b = i5;
            iArr2[i3] = i5;
            int x2 = this.mem[i4];
            this.a ^= this.a >>> 6;
            int j3 = j2 + 1;
            this.a += this.mem[j2];
            int[] iArr3 = this.mem;
            int y2 = this.mem[(x2 & 1020) >> 2] + this.a + this.b;
            iArr3[i4] = y2;
            int[] iArr4 = this.rsl;
            int i6 = i4 + 1;
            int i7 = this.mem[((y2 >> 8) & 1020) >> 2] + x2;
            this.b = i7;
            iArr4[i4] = i7;
            int x3 = this.mem[i6];
            this.a ^= this.a << 2;
            int j4 = j3 + 1;
            this.a += this.mem[j3];
            int[] iArr5 = this.mem;
            int y3 = this.mem[(x3 & 1020) >> 2] + this.a + this.b;
            iArr5[i6] = y3;
            int[] iArr6 = this.rsl;
            int i8 = i6 + 1;
            int i9 = this.mem[((y3 >> 8) & 1020) >> 2] + x3;
            this.b = i9;
            iArr6[i6] = i9;
            int x4 = this.mem[i8];
            this.a ^= this.a >>> 16;
            j = j4 + 1;
            this.a += this.mem[j4];
            int[] iArr7 = this.mem;
            int y4 = this.mem[(x4 & 1020) >> 2] + this.a + this.b;
            iArr7[i8] = y4;
            int[] iArr8 = this.rsl;
            i3 = i8 + 1;
            int i10 = this.mem[((y4 >> 8) & 1020) >> 2] + x4;
            this.b = i10;
            iArr8[i8] = i10;
        }
        int j5 = 0;
        while (j5 < 128) {
            int x5 = this.mem[i3];
            this.a ^= this.a << 13;
            int j6 = j5 + 1;
            this.a += this.mem[j5];
            int[] iArr9 = this.mem;
            int y5 = this.mem[(x5 & 1020) >> 2] + this.a + this.b;
            iArr9[i3] = y5;
            int[] iArr10 = this.rsl;
            int i11 = i3 + 1;
            int i12 = this.mem[((y5 >> 8) & 1020) >> 2] + x5;
            this.b = i12;
            iArr10[i3] = i12;
            int x6 = this.mem[i11];
            this.a ^= this.a >>> 6;
            int j7 = j6 + 1;
            this.a += this.mem[j6];
            int[] iArr11 = this.mem;
            int y6 = this.mem[(x6 & 1020) >> 2] + this.a + this.b;
            iArr11[i11] = y6;
            int[] iArr12 = this.rsl;
            int i13 = i11 + 1;
            int i14 = this.mem[((y6 >> 8) & 1020) >> 2] + x6;
            this.b = i14;
            iArr12[i11] = i14;
            int x7 = this.mem[i13];
            this.a ^= this.a << 2;
            int j8 = j7 + 1;
            this.a += this.mem[j7];
            int[] iArr13 = this.mem;
            int y7 = this.mem[(x7 & 1020) >> 2] + this.a + this.b;
            iArr13[i13] = y7;
            int[] iArr14 = this.rsl;
            int i15 = i13 + 1;
            int i16 = this.mem[((y7 >> 8) & 1020) >> 2] + x7;
            this.b = i16;
            iArr14[i13] = i16;
            int x8 = this.mem[i15];
            this.a ^= this.a >>> 16;
            j5 = j8 + 1;
            this.a += this.mem[j8];
            int[] iArr15 = this.mem;
            int y8 = this.mem[(x8 & 1020) >> 2] + this.a + this.b;
            iArr15[i15] = y8;
            int[] iArr16 = this.rsl;
            i3 = i15 + 1;
            int i17 = this.mem[((y8 >> 8) & 1020) >> 2] + x8;
            this.b = i17;
            iArr16[i15] = i17;
        }
    }

    public final void Init(boolean flag) {
        int h = -1640531527;
        int g = -1640531527;
        int f = -1640531527;
        int e = -1640531527;
        int d = -1640531527;
        int c = -1640531527;
        int b = -1640531527;
        int a = -1640531527;
        for (int i = 0; i < 4; i++) {
            int a2 = a ^ (b << 11);
            int d2 = d + a2;
            int b2 = (b + c) ^ (c >>> 2);
            int e2 = e + b2;
            int c2 = (c + d2) ^ (d2 << 8);
            int f2 = f + c2;
            d = (d2 + e2) ^ (e2 >>> 16);
            int g2 = g + d;
            e = (e2 + f2) ^ (f2 << 10);
            int h2 = h + e;
            f = (f2 + g2) ^ (g2 >>> 4);
            int a3 = a2 + f;
            g = (g2 + h2) ^ (h2 << 8);
            b = b2 + g;
            h = (h2 + a3) ^ (a3 >>> 9);
            c = c2 + h;
            a = a3 + b;
        }
        for (int i2 = 0; i2 < 256; i2 += 8) {
            if (flag) {
                a += this.rsl[i2];
                b += this.rsl[i2 + 1];
                c += this.rsl[i2 + 2];
                d += this.rsl[i2 + 3];
                e += this.rsl[i2 + 4];
                f += this.rsl[i2 + 5];
                g += this.rsl[i2 + 6];
                h += this.rsl[i2 + 7];
            }
            int a4 = a ^ (b << 11);
            int d3 = d + a4;
            int b3 = (b + c) ^ (c >>> 2);
            int e3 = e + b3;
            int c3 = (c + d3) ^ (d3 << 8);
            int f3 = f + c3;
            d = (d3 + e3) ^ (e3 >>> 16);
            int g3 = g + d;
            e = (e3 + f3) ^ (f3 << 10);
            int h3 = h + e;
            f = (f3 + g3) ^ (g3 >>> 4);
            int a5 = a4 + f;
            g = (g3 + h3) ^ (h3 << 8);
            b = b3 + g;
            h = (h3 + a5) ^ (a5 >>> 9);
            c = c3 + h;
            a = a5 + b;
            this.mem[i2] = a;
            this.mem[i2 + 1] = b;
            this.mem[i2 + 2] = c;
            this.mem[i2 + 3] = d;
            this.mem[i2 + 4] = e;
            this.mem[i2 + 5] = f;
            this.mem[i2 + 6] = g;
            this.mem[i2 + 7] = h;
        }
        if (flag) {
            for (int i3 = 0; i3 < 256; i3 += 8) {
                int a6 = a + this.mem[i3];
                int b4 = b + this.mem[i3 + 1];
                int c4 = c + this.mem[i3 + 2];
                int d4 = d + this.mem[i3 + 3];
                int e4 = e + this.mem[i3 + 4];
                int f4 = f + this.mem[i3 + 5];
                int a7 = a6 ^ (b4 << 11);
                int d5 = d4 + a7;
                int b5 = (b4 + c4) ^ (c4 >>> 2);
                int e5 = e4 + b5;
                int c5 = (c4 + d5) ^ (d5 << 8);
                int f5 = f4 + c5;
                d = (d5 + e5) ^ (e5 >>> 16);
                int g4 = g + this.mem[i3 + 6] + d;
                e = (e5 + f5) ^ (f5 << 10);
                int h4 = h + this.mem[i3 + 7] + e;
                f = (f5 + g4) ^ (g4 >>> 4);
                int a8 = a7 + f;
                g = (g4 + h4) ^ (h4 << 8);
                b = b5 + g;
                h = (h4 + a8) ^ (a8 >>> 9);
                c = c5 + h;
                a = a8 + b;
                this.mem[i3] = a;
                this.mem[i3 + 1] = b;
                this.mem[i3 + 2] = c;
                this.mem[i3 + 3] = d;
                this.mem[i3 + 4] = e;
                this.mem[i3 + 5] = f;
                this.mem[i3 + 6] = g;
                this.mem[i3 + 7] = h;
            }
        }
        Isaac();
        this.count = 256;
    }

    public final int val() {
        int i = this.count;
        this.count = i - 1;
        if (i == 0) {
            Isaac();
            this.count = 255;
        }
        return this.rsl[this.count];
    }
}
