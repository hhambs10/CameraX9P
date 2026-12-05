package com.camerax9p.probe;

import android.graphics.Bitmap;
import android.graphics.Color;

final class PhotoNoiseReduction {
    private PhotoNoiseReduction() {}

    // Compact bilateral kernel, following Tomasi and Manduchi (ICCV 1998).
    // Range weights use RGB distance; the spatial Gaussian gives diagonal samples less weight.
    private static final int[] SPATIAL = {4, 3, 2, 0, 1};
    private static final int[] RANGE = new int[256];
    static {
        for (int d = 0; d < RANGE.length; d++) RANGE[d] = (int) Math.round(256 * Math.exp(-d * d / (2.0 * 20 * 20)));
    }

    static void apply(Bitmap bitmap, int strength) {
        int width = bitmap.getWidth(), height = bitmap.getHeight();
        if (width < 5 || height < 5 || strength <= 0) return;
        float blend = Math.min(100, strength) / 100f;
        int[][] rows = new int[5][width];
        int[] out = new int[width];
        for (int j = 0; j < 4; j++) bitmap.getPixels(rows[j], 0, width, 0, j, width, 1);

        for (int y = 2; y < height - 2; y++) {
            bitmap.getPixels(rows[4], 0, width, 0, y + 2, width, 1);
            for (int x = 2; x < width - 2; x++) {
                int center = rows[2][x];
                int r = Color.red(center), g = Color.green(center), b = Color.blue(center);
                int dr = 0, dg = 0, db = 0, total = 256 * 4;
                for (int j = 0; j < 5; j++) {
                    int radius = 2 - Math.abs(j - 2);
                    for (int dx = -radius; dx <= radius; dx++) {
                        if (j == 2 && dx == 0) continue;
                        int pixel = rows[j][x + dx];
                        int rd = Color.red(pixel) - r, gd = Color.green(pixel) - g, bd = Color.blue(pixel) - b;
                        int distance = Math.max(Math.abs(rd), Math.max(Math.abs(gd), Math.abs(bd)));
                        int weight = RANGE[distance] * SPATIAL[(j - 2) * (j - 2) + dx * dx];
                        dr += weight * rd;
                        dg += weight * gd;
                        db += weight * bd;
                        total += weight;
                    }
                }
                float scale = blend / total;
                out[x] = Color.rgb(r + Math.round(dr * scale), g + Math.round(dg * scale), b + Math.round(db * scale));
            }
            bitmap.setPixels(out, 2, width, 2, y, width - 4, 1);
            int[] used = rows[0];
            System.arraycopy(rows, 1, rows, 0, 4);

            rows[4] = used;
        }
    }
}
