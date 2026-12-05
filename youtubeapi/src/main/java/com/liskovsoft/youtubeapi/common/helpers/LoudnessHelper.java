package com.liskovsoft.youtubeapi.common.helpers;

/**
 * Loudness normalization as done by the YouTube web player (base.js):<br/>
 * {@code Math.min(1, Math.pow(10, -loudnessDb / 20))}<br/>
 * Loud videos are turned down to the reference level, quiet ones are left as is (never boosted).
 */
public final class LoudnessHelper {
    private LoudnessHelper() {
    }

    /**
     * @param loudnessDb {@code playerConfig.audioConfig.loudnessDb}: how much louder than the reference the video is (0 when unknown, e.g. live)
     * @return volume multiplier in the range (0, 1]
     */
    public static float getVolumeLevel(float loudnessDb) {
        if (Float.isNaN(loudnessDb) || Float.isInfinite(loudnessDb)) {
            return 1.0f;
        }

        return (float) Math.min(1.0, Math.pow(10.0, -loudnessDb / 20.0));
    }
}
