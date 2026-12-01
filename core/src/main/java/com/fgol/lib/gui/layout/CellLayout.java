package com.fgol.lib.gui.layout;

import com.fgol.lib.gfx.ClipRect;
import com.fgol.lib.gui.control.GuiContainer;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class CellLayout extends ScreenLayout {
    public ClipRect[][] cellClipRect;
    public GuiContainer[][] cellContainers;
    public int[][] cellLayout;
    public int[][] cellProportions;
    public int cellRows;
    public boolean debugLayout = false;
    ClipRect newRect = new ClipRect(0, 0, 0, 0);
    ClipRect oldRect;
    public int[] rowProportions;

    public CellLayout(int rows) {
        init(rows);
    }

    public void init(int rows) {
        this.cellRows = rows;
        this.cellContainers = new GuiContainer[rows][];
        this.cellProportions = new int[rows][];
        this.cellLayout = new int[rows][];
        this.cellClipRect = new ClipRect[rows][];
        this.rowProportions = new int[rows];
    }

    public void setRow(int row, int cells, int proportion) {
        if (cells <= 1) {
            cells = 1;
        }
        this.rowProportions[row] = proportion;
        this.cellProportions[row] = new int[cells];
        this.cellClipRect[row] = new ClipRect[cells];
        for (int i = 0; i < cells; i++) {
            this.cellProportions[row][i] = 1;
            this.cellClipRect[row][i] = new ClipRect(0, 0, 0, 0);
        }
        this.cellLayout[row] = new int[cells];
        this.cellContainers[row] = new GuiContainer[cells];
    }

    public void setRowFlags(int row, int proportion) {
        this.rowProportions[row] = proportion;
    }

    public void setCell(int row, int cell, GuiContainer container, int proportion, int layout) {
        this.cellProportions[row][cell] = proportion;
        this.cellLayout[row][cell] = layout;
        this.cellContainers[row][cell] = container;
        if (container != null) {
            container.parentLayout = this;
        }
    }

    public void setCellFlags(int row, int cell, int proportion, int layout) {
        this.cellProportions[row][cell] = proportion;
        this.cellLayout[row][cell] = layout;
    }

    @Override // com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        super.layout();
        int[] row_y0 = new int[this.cellRows];
        int[] row_h = new int[this.cellRows];
        int totalproportion = 0;
        for (int i = 0; i < this.cellRows; i++) {
            if (this.rowProportions[i] != -1) {
                totalproportion += this.rowProportions[i];
            }
        }
        int sum = 0;
        int fixed_space = 0;
        for (int row = 0; row < this.cellRows; row++) {
            int max_h = 0;
            for (int i2 = 0; i2 < this.cellContainers[row].length; i2++) {
                if (this.cellContainers[row][i2] != null) {
                    this.cellContainers[row][i2].layout();
                    if (max_h <= this.cellContainers[row][i2].clipRect.h) {
                        max_h = this.cellContainers[row][i2].clipRect.h;
                    }
                }
            }
            if (this.rowProportions[row] == -1) {
                fixed_space += max_h;
            }
        }
        int variable_space = this.clipRect.h - fixed_space;
        if (variable_space <= 0 || totalproportion <= 0) {
            variable_space = 0;
            this.clipRect.h = (short) fixed_space;
            totalproportion = 1;
        }
        int fixed_space2 = 0;
        for (int row2 = 0; row2 < this.cellRows; row2++) {
            row_y0[row2] = ((sum * variable_space) / totalproportion) + fixed_space2;
            if (this.rowProportions[row2] != -1) {
                sum += this.rowProportions[row2];
            } else {
                int max_h2 = 0;
                for (int i3 = 0; i3 < this.cellContainers[row2].length; i3++) {
                    if (this.cellContainers[row2][i3] != null && max_h2 <= this.cellContainers[row2][i3].clipRect.h) {
                        max_h2 = this.cellContainers[row2][i3].clipRect.h;
                    }
                }
                fixed_space2 += max_h2;
            }
            row_h[row2] = (((sum * variable_space) / totalproportion) + fixed_space2) - row_y0[row2];
        }
        int max_width = 0;
        for (int row3 = 0; row3 < this.cellRows; row3++) {
            int sum2 = 0;
            int totalproportion2 = 0;
            int fixed_space3 = 0;
            for (int i4 = 0; i4 < this.cellProportions[row3].length; i4++) {
                if (this.cellProportions[row3][i4] != -1) {
                    totalproportion2 += this.cellProportions[row3][i4];
                } else if (this.cellContainers[row3][i4] != null) {
                    fixed_space3 += this.cellContainers[row3][i4].clipRect.w;
                }
            }
            int variable_space2 = this.clipRect.w - fixed_space3;
            if (variable_space2 <= 0 || totalproportion2 <= 0) {
                variable_space2 = 0;
                if (max_width <= fixed_space3) {
                    max_width = fixed_space3;
                }
                totalproportion2 = 1;
            } else {
                max_width = this.clipRect.w;
            }
            int fixed_space4 = 0;
            for (int i5 = 0; i5 < this.cellProportions[row3].length; i5++) {
                GuiContainer container = this.cellContainers[row3][i5];
                int y0 = row_y0[row3];
                int h = row_h[row3];
                int x0 = ((sum2 * variable_space2) / totalproportion2) + fixed_space4;
                if (this.cellProportions[row3][i5] != -1) {
                    sum2 += this.cellProportions[row3][i5];
                } else if (container != null) {
                    fixed_space4 += container.clipRect.w;
                }
                int w = (((sum2 * variable_space2) / totalproportion2) + fixed_space4) - x0;
                this.cellClipRect[row3][i5].x0 = (short) x0;
                this.cellClipRect[row3][i5].y0 = (short) y0;
                this.cellClipRect[row3][i5].w = (short) w;
                this.cellClipRect[row3][i5].h = (short) h;
                if (container != null) {
                    if ((this.cellLayout[row3][i5] & 2) != 0) {
                        container.clipRect.y0 = (short) (((h - container.clipRect.h) / 2) + y0);
                    } else if ((this.cellLayout[row3][i5] & 64) != 0) {
                        container.clipRect.y0 = (short) y0;
                    } else if ((this.cellLayout[row3][i5] & 128) != 0) {
                        container.clipRect.y0 = (short) ((y0 + h) - container.clipRect.h);
                    } else {
                        container.clipRect.y0 = (short) y0;
                        container.clipRect.h = (short) h;
                    }
                    if ((this.cellLayout[row3][i5] & 1) != 0) {
                        container.clipRect.x0 = (short) (((w - container.clipRect.w) / 2) + x0);
                    } else if ((this.cellLayout[row3][i5] & 16) != 0) {
                        container.clipRect.x0 = (short) x0;
                    } else if ((this.cellLayout[row3][i5] & 32) != 0) {
                        container.clipRect.x0 = (short) ((x0 + w) - container.clipRect.w);
                    } else {
                        container.clipRect.x0 = (short) x0;
                        container.clipRect.w = (short) w;
                    }
                    container.layout();
                }
            }
        }
        if (max_width != 0) {
            this.clipRect.w = (short) max_width;
        }
    }

    @Override // com.fgol.lib.gui.layout.ScreenLayout
    public void open() {
        ScreenLayout screen;
        super.open();
        for (int row = 0; row < this.cellRows; row++) {
            if (this.cellContainers[row] != null) {
                for (int i = 0; i < this.cellContainers[row].length; i++) {
                    if ((this.cellContainers[row][i] instanceof ScreenLayout) && (screen = (ScreenLayout) this.cellContainers[row][i]) != null) {
                        screen.open();
                    }
                }
            }
        }
    }

    @Override // com.fgol.lib.gui.layout.ScreenLayout
    public void close() {
        ScreenLayout screen;
        for (int row = 0; row < this.cellRows; row++) {
            if (this.cellContainers[row] != null) {
                for (int i = 0; i < this.cellContainers[row].length; i++) {
                    if ((this.cellContainers[row][i] instanceof ScreenLayout) && (screen = (ScreenLayout) this.cellContainers[row][i]) != null) {
                        screen.close();
                    }
                }
            }
        }
        super.close();
    }

    @Override // com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void process() {
        for (int row = 0; row < this.cellRows; row++) {
            if (this.cellContainers[row] != null) {
                for (int i = 0; i < this.cellContainers[row].length; i++) {
                    GuiContainer container = this.cellContainers[row][i];
                    if (container != null) {
                        container.clipRect.translate(this.clipRect);
                        container.process();
                        container.clipRect.untranslate(this.clipRect);
                    }
                }
            }
        }
        super.process();
    }

    /* JADX WARN: Code duplicated, block: B:28:0x00aa A[Catch: Exception -> 0x00f9, TryCatch #0 {Exception -> 0x00f9, blocks: (B:14:0x0021, B:16:0x0057, B:17:0x0060, B:19:0x007e, B:20:0x0087, B:22:0x0095, B:24:0x009b, B:25:0x00a2, B:31:0x00ef, B:30:0x00e4, B:26:0x00a6, B:28:0x00aa, B:29:0x00e0), top: B:38:0x0021 }] */
    /* JADX WARN: Code duplicated, block: B:45:0x00e0 A[SYNTHETIC] */
    @Override // com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        for (int row = 0; row < this.cellRows; row++) {
            if (this.cellContainers[row] != null && this.rowProportions[row] != 0) {
                for (int i = 0; i < this.cellContainers[row].length; i++) {
                    GuiContainer container = this.cellContainers[row][i];
                    if (container != null) {
                        try {
                            this.oldRect = container.clipRect;
                            this.newRect.x0 = (short) (this.clipRect.x0 + container.clipRect.x0);
                            this.newRect.y0 = (short) (this.clipRect.y0 + container.clipRect.y0);
                            this.newRect.w = (short) ((this.newRect.x0 + container.clipRect.w < this.clipRect.x0 + this.clipRect.w ? this.newRect.x0 + container.clipRect.w : this.clipRect.x0 + this.clipRect.w) - this.newRect.x0);
                            this.newRect.h = (short) ((this.newRect.y0 + container.clipRect.h < this.clipRect.y0 + this.clipRect.h ? this.newRect.y0 + container.clipRect.h : this.clipRect.y0 + this.clipRect.h) - this.newRect.y0);
                            if (this.newRect.w > 0 && this.newRect.h > 0) {
                                container.clipRect = this.newRect;
                                container.paint(g);
                            }
                            container.clipRect = this.oldRect;
                            if (this.debugLayout) {
                                g.setColor(-65536);
                                g.drawRect(this.clipRect.x0 + this.cellClipRect[row][i].x0, this.clipRect.y0 + this.cellClipRect[row][i].y0, this.cellClipRect[row][i].w - 1, this.cellClipRect[row][i].h - 1);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        // REPAIR R7: in the dex the null-container branch jumps to the shared debug block, which lies
                        // inside the try range (smali :cond_1 between :try_start_0 and :try_end_0); jadx copied it
                        // outside the try.
                        try {
                            if (this.debugLayout) {
                                g.setColor(-65536);
                                g.drawRect(this.clipRect.x0 + this.cellClipRect[row][i].x0, this.clipRect.y0 + this.cellClipRect[row][i].y0, this.cellClipRect[row][i].w - 1, this.cellClipRect[row][i].h - 1);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
        super.paint(g);
    }
}
