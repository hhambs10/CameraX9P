package com.camerax9p.probe;

import android.content.Context;
import android.opengl.GLES20;
import androidx.media3.common.VideoFrameProcessingException;
import androidx.media3.common.util.GlProgram;
import androidx.media3.common.util.GlUtil;
import androidx.media3.common.util.Size;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.effect.BaseGlShaderProgram;
import androidx.media3.effect.GlEffect;

@androidx.annotation.OptIn(markerClass = UnstableApi.class)
record VideoNoiseReduction(int strength) implements GlEffect {
    private static final String VERTEX = """
        attribute vec4 position;
        varying vec2 uv;
        void main() {
            gl_Position = position;
            uv = position.xy * 0.5 + 0.5;
        }
        """;
    private static final String FRAGMENT = """
        precision highp float;
        varying vec2 uv;
        uniform sampler2D frame;
        uniform vec2 texel;
        uniform float amount;
        void main() {
            vec4 center = texture2D(frame, uv);
            vec3 sum = 4.0 * center.rgb;
            float total = 4.0;
            for (int y = -2; y <= 2; y++) {
                for (int x = -2; x <= 2; x++) {
                    int r2 = x*x + y*y;
                    if (r2 == 0 || r2 > 4) continue;
                    vec3 sampleColor = texture2D(frame, uv + vec2(float(x), float(y)) * texel).rgb;
                    vec3 diff = abs(sampleColor - center.rgb);
                    float d = max(diff.r, max(diff.g, diff.b));
                    float weight = (r2 == 1 ? 3.0 : r2 == 2 ? 2.0 : 1.0) * exp(-81.28 * d*d);
                    sum += weight * sampleColor;
                    total += weight;
                }
            }
            gl_FragColor = vec4(mix(center.rgb, sum / total, amount), center.a);
        }
        """;

    @Override public BaseGlShaderProgram toGlShaderProgram(Context context, boolean useHdr)
            throws VideoFrameProcessingException {
        try {
            GlProgram program = new GlProgram(VERTEX, FRAGMENT);
            program.setBufferAttribute("position", GlUtil.getNormalizedCoordinateBounds(), 4);
            program.setFloatUniform("amount", strength / 100f);
            return new BaseGlShaderProgram(useHdr, 1) {
                @Override public Size configure(int width, int height) {
                    program.setFloatsUniform("texel", new float[]{1f / width, 1f / height});
                    return new Size(width, height);
                }

                @Override public void drawFrame(int textureId, long presentationTimeUs) throws VideoFrameProcessingException {
                    try {
                        program.use();
                        program.setSamplerTexIdUniform("frame", textureId, 0);
                        program.bindAttributesAndUniforms();
                        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
                        GlUtil.checkGlError();
                    } catch (GlUtil.GlException e) {
                        throw new VideoFrameProcessingException(e, presentationTimeUs);
                    }
                }

                @Override public void release() throws VideoFrameProcessingException {
                    try {
                        program.delete();
                    } catch (GlUtil.GlException e) {
                        throw new VideoFrameProcessingException(e);
                    } finally {
                        super.release();
                    }
                }
            };
        } catch (GlUtil.GlException e) {
            throw new VideoFrameProcessingException(e);
        }
    }
}
