package com.camerax9p.probe;

import android.graphics.Matrix;
import androidx.media3.effect.MatrixTransformation;
import java.util.ArrayList;

/** Per-clip path in upright, unmirrored output coordinates. */
@androidx.annotation.OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
final class SubjectFraming {
    private record Sample(long ns, float x, float y, float scale) {}
    private final ArrayList<Sample> path = new ArrayList<>();

    synchronized void add(long ns, float x, float y) {
        path.add(new Sample(ns, x, y, 1.6f));
    }

    synchronized void release(long ns) {
        if (!path.isEmpty() && path.get(path.size() - 1).scale > 1f) {
            path.add(new Sample(ns, .5f, .5f, 1f));
        }
    }

    synchronized boolean hasSamples() { return !path.isEmpty(); }

    synchronized MatrixTransformation effect(long startNs) {
        var samples = java.util.List.copyOf(path);
        return timeUs -> {
            long now = startNs + timeUs * 1000;
            int lo = 0, hi = samples.size();
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (samples.get(mid).ns <= now) lo = mid + 1;
                else hi = mid;
            }
            Matrix matrix = new Matrix();
            if (samples.isEmpty()) return matrix;
            Sample b = samples.get(Math.min(lo, samples.size() - 1));
            Sample a = lo == 0 ? new Sample(startNs, .5f, .5f, 1f) : samples.get(lo - 1);
            // Hold the previous framing through gaps, then pan to the reacquired target.
            long from = Math.max(a.ns, b.ns - 200_000_000L);
            float t = b.ns <= from ? 1 : Math.max(0, Math.min(1, (float)(now - from) / (b.ns - from)));
            float x = a.x + t * (b.x - a.x), y = a.y + t * (b.y - a.y);
            float scale = a.scale + t * (b.scale - a.scale);
            matrix.setScale(scale, scale);
            matrix.postTranslate(offset(.5f - x, scale), offset(y - .5f, scale));
            return matrix;
        };
    }

    private static float offset(float distance, float scale) {
        return Math.max(1 - scale, Math.min(scale - 1, 2 * distance * scale));
    }
}
