package com.camerax9p.probe;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.view.TextureView;

/** Matches a small textured patch in normalized viewfinder coordinates. Main thread only. */
final class SubjectTracker {
    private static final int SIZE = 144, RADIUS = 6, SIDE = 2 * RADIUS + 1;
    private final int[] pixels = new int[SIZE * SIZE];
    private final int[] gray = new int[SIZE * SIZE];
    private final float[] pattern = new float[SIDE * SIDE];
    private Bitmap sample;
    private int cx, cy, misses;
    private double energy;
    boolean selected, found;
    float x() { return (cx + .5f) / SIZE; }
    float y() { return (cy + .5f) / SIZE; }

    void clear() { selected = found = false; }
    void select(float x, float y) {
        cx = clamp(Math.round(x * SIZE - .5f));
        cy = clamp(Math.round(y * SIZE - .5f));
        selected = true;
        found = false;
        misses = 0;
        energy = -1;
    }

    boolean sample(TextureView view, Rect frame) {
        if (!selected || frame.isEmpty() || !view.isAvailable() || misses >= 4) return false;
        if (sample == null) sample = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        if (view.getBitmap(sample) == null) return false;
        sample.getPixels(pixels, 0, SIZE, 0, 0, SIZE, SIZE);
        for (int y = 0; y < SIZE; y++) {
            int row = index(frame.top, frame.height(), y, view.getHeight()) * SIZE;
            for (int x = 0; x < SIZE; x++) {
                int rgb = pixels[row + index(frame.left, frame.width(), x, view.getWidth())];
                gray[y * SIZE + x] = ((rgb >> 16 & 255) + 2 * (rgb >> 8 & 255) + (rgb & 255)) / 4;
            }
        }
        if (energy < 0) {
            int i = 0, sum = 0;
            for (int y = -RADIUS; y <= RADIUS; y++)
                for (int x = -RADIUS; x <= RADIUS; x++)
                    sum += (int)(pattern[i++] = gray[(cy + y) * SIZE + cx + x]);
            energy = 0;
            for (i = 0; i < pattern.length; i++) {
                pattern[i] -= (float) sum / pattern.length;
                energy += pattern[i] * pattern[i];
            }
            found = energy > 16 * pattern.length;
            if (!found) misses = 4;
            return found;
        }
        double best = .68;
        int bx = cx, by = cy;
        found = false;
        for (int y = clamp(cy - 13); y <= clamp(cy + 13); y++) {
            for (int x = clamp(cx - 13); x <= clamp(cx + 13); x++) {
                int sum = 0, squares = 0, i = 0;
                double dot = 0;
                for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                    int start = (y + dy) * SIZE + x - RADIUS;
                    for (int dx = 0; dx < SIDE; dx++) {
                        int v = gray[start + dx];
                        dot += v * pattern[i++];
                        sum += v;
                        squares += v * v;
                    }
                }
                double variance = squares - (double)sum * sum / pattern.length;
                if (variance < 4 * pattern.length) continue;
                double score = dot / Math.sqrt(energy * variance)
                    - .001 * (Math.abs(x - cx) + Math.abs(y - cy));
                if (score > best) { best = score; bx = x; by = y; found = true; }
            }
        }
        cx = bx;
        cy = by;
        misses = found ? 0 : misses + 1;
        return found;
    }

    private static int index(int start, int length, int pixel, int viewSize) {
        return Math.max(0, Math.min(SIZE - 1, (int)((start * SIZE + (pixel + .5f) * length) / viewSize)));
    }

    private static int clamp(int value) {
        return Math.max(RADIUS, Math.min(SIZE - RADIUS - 1, value));
    }
}
