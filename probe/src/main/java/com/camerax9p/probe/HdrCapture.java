package com.camerax9p.probe;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageFormat;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.params.DynamicRangeProfiles;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.Build;
import android.util.Size;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

final class HdrCapture {
    private HdrCapture() {}

    static boolean ultraJpeg(CameraCharacteristics camera, int width, int height) {
        if (Build.VERSION.SDK_INT < 34 || camera == null) return false;
        var map = camera.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
        if (map == null || !map.isOutputSupportedFor(ImageFormat.JPEG_R)) return false;
        Size[] sizes = map.getOutputSizes(ImageFormat.JPEG_R);
        return sizes != null && Arrays.asList(sizes).contains(new Size(width, height));
    }

    static boolean hlg(CameraCharacteristics camera) {
        if (Build.VERSION.SDK_INT < 33 || camera == null) return false;
        var profiles = camera.get(CameraCharacteristics.REQUEST_AVAILABLE_DYNAMIC_RANGE_PROFILES);
        if (profiles == null || !profiles.getSupportedProfiles().contains(DynamicRangeProfiles.HLG10)) return false;
        var compatible = profiles.getProfileCaptureRequestConstraints(DynamicRangeProfiles.HLG10);
        return compatible.isEmpty() || compatible.contains(DynamicRangeProfiles.STANDARD);
    }

    private record EncoderSize(int width, int height, int fps) {}
    private static final java.util.Map<EncoderSize, Boolean> encoders = new java.util.HashMap<>();

    static boolean canEncode(int width, int height, int fps) {
        return encoders.computeIfAbsent(new EncoderSize(width, height, fps), HdrCapture::findEncoder);
    }

    private static boolean findEncoder(EncoderSize size) {
        int width = size.width(), height = size.height(), fps = size.fps();
        MediaFormat format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_HEVC, width, height);
        format.setInteger(MediaFormat.KEY_PROFILE, MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, fps);
        try {
            return new MediaCodecList(MediaCodecList.REGULAR_CODECS).findEncoderForFormat(format) != null;
        } catch (IllegalArgumentException | IllegalStateException unavailable) {
            return false;
        }
    }

    static boolean hasGainmap(File file) {
        if (Build.VERSION.SDK_INT < 34) return false;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 4;
        Bitmap photo = BitmapFactory.decodeFile(file.getPath(), options);
        if (photo == null) return false;
        try { return photo.hasGainmap(); }
        finally { photo.recycle(); }
    }

    static boolean isHlg(File file) {
        MediaExtractor extractor = new MediaExtractor();
        try {
            extractor.setDataSource(file.getPath());
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat track = extractor.getTrackFormat(i);
                if (!MediaFormat.MIMETYPE_VIDEO_HEVC.equals(track.getString(MediaFormat.KEY_MIME))) continue;
                return track.getInteger(MediaFormat.KEY_COLOR_TRANSFER, -1) == MediaFormat.COLOR_TRANSFER_HLG
                    && track.getInteger(MediaFormat.KEY_COLOR_STANDARD, -1) == MediaFormat.COLOR_STANDARD_BT2020
                    && track.getInteger(MediaFormat.KEY_PROFILE, -1) == MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10;
            }
            return false;
        } catch (IOException | RuntimeException unreadable) {
            return false;
        } finally { extractor.release(); }
    }
}
