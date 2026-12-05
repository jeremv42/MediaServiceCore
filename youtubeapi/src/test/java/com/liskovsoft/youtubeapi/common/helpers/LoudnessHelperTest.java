package com.liskovsoft.youtubeapi.common.helpers;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Same result as the YouTube web player
 */
public class LoudnessHelperTest {
    private static final float DELTA = 0.001f;

    @Test
    public void aLoudVideoIsTurnedDown() {
        assertEquals(0.708f, LoudnessHelper.getVolumeLevel(3f, null, null), DELTA);
        assertEquals(0.562f, LoudnessHelper.getVolumeLevel(5f, null, null), DELTA);
        assertEquals(0.501f, LoudnessHelper.getVolumeLevel(6f, null, null), DELTA);
        assertEquals(0.316f, LoudnessHelper.getVolumeLevel(10f, null, null), DELTA);
    }

    @Test
    public void aLouderVideoIsNeverPlayedLouder() {
        float previous = 1.0f;
        for (float db = 0; db <= 20; db += 0.5f) {
            float level = LoudnessHelper.getVolumeLevel(db, null, null);
            assertTrue(level <= previous);
            previous = level;
        }
    }

    @Test
    public void aQuietVideoIsNotBoosted() {
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(-5f, null, null), DELTA);
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(-0.1f, null, null), DELTA);
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(0f, -20f, -14f), DELTA);
    }

    @Test
    public void anUnknownLoudnessLeavesTheVolumeAsIs() {
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(0f, null, null), DELTA);
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(Float.NaN, null, null), DELTA);
    }

    @Test
    public void theAbsoluteLoudnessIsBroughtDownToTheTarget() {
        // -9 LKFS track, -14 LKFS target: 5 dB lower
        assertEquals(0.562f, LoudnessHelper.getVolumeLevel(0f, -9f, -14f), DELTA);
    }

    @Test
    public void theAbsoluteLoudnessWinsOverTheRelativeOne() {
        // Web player response 2025.11.10: loudnessDb -0.69, track -14.69 LKFS, target -14 LKFS
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(-0.69f, -14.69f, -14f), DELTA);
        // the target differs from the loudnessDb reference: the target is what counts
        assertEquals(0.708f, LoudnessHelper.getVolumeLevel(-5f, -11f, -14f), DELTA);
    }

    @Test
    public void withoutATargetTheTrackIsLeftAsIs() {
        assertEquals(1.0f, LoudnessHelper.getVolumeLevel(6f, -8f, null), DELTA);
    }
}
