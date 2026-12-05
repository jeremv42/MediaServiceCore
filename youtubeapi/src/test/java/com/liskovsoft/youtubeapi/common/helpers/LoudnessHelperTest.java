package com.liskovsoft.youtubeapi.common.helpers;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Same result as the YouTube web player: Math.min(1, 10 ** (-loudnessDb / 20))
 */
public class LoudnessHelperTest {
    private static final float DELTA = 0.001f;

    @Test
    public void aLoudVideoIsTurnedDown() {
        assertEquals(0.708f, LoudnessHelper.getVolumeLevel(3f), DELTA);
        assertEquals(0.562f, LoudnessHelper.getVolumeLevel(5f), DELTA);
        assertEquals(0.501f, LoudnessHelper.getVolumeLevel(6f), DELTA);
        assertEquals(0.316f, LoudnessHelper.getVolumeLevel(10f), DELTA);
    }

    @Test
    public void aLouderVideoIsNeverPlayedLouder() {
        float previous = 1.0f;
        for (float db = 0; db <= 20; db += 0.5f) {
            float level = LoudnessHelper.getVolumeLevel(db);
            assertEquals(true, level <= previous);
            previous = level;
        }
    }

    @Test
    public void aQuietVideoIsNotBoosted() {
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(-5f), DELTA);
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(-0.1f), DELTA);
    }

    @Test
    public void anUnknownLoudnessLeavesTheVolumeAsIs() {
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(0f), DELTA);
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(Float.NaN), DELTA);
    }
}
