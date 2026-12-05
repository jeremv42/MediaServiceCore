package com.liskovsoft.youtubeapi.common.helpers;

import androidx.annotation.Nullable;

/**
 * Loudness normalization as done by the YouTube web player (base.js).<br/>
 * Loud videos are turned down to the target level, quiet ones are left as is (never boosted).
 */
public final class LoudnessHelper {
    private LoudnessHelper() {
    }

    /**
     * All values come from {@code playerConfig.audioConfig}.<br/>
     * With an absolute loudness: {@code min(1, 10^(min(loudnessTargetLkfs - trackAbsoluteLoudnessLkfs, 0) / 20))}<br/>
     * Without it: {@code min(1, 10^(-loudnessDb / 20))}
     *
     * @param loudnessDb how much louder than the reference the video is (0 when unknown, e.g. live)
     * @param trackAbsoluteLoudnessLkfs loudness of the track, null when unknown
     * @param loudnessTargetLkfs loudness to bring the track down to, null when none (the track is left as is)
     * @return volume multiplier in the range (0, 1]
     */
    public static float getVolumeLevel(float loudnessDb, @Nullable Float trackAbsoluteLoudnessLkfs, @Nullable Float loudnessTargetLkfs) {
        double gainDb;

        if (isKnown(trackAbsoluteLoudnessLkfs)) {
            double target = isKnown(loudnessTargetLkfs) ? loudnessTargetLkfs : Double.POSITIVE_INFINITY;
            gainDb = Math.min(target - trackAbsoluteLoudnessLkfs, 0);
        } else {
            gainDb = -loudnessDb;
        }

        if (Double.isNaN(gainDb) || Double.isInfinite(gainDb)) {
            return 1.0f;
        }

        return (float) Math.min(1.0, Math.pow(10.0, gainDb / 20.0));
    }

    private static boolean isKnown(@Nullable Float value) {
        return value != null && !value.isNaN() && !value.isInfinite();
    }
}
