package com.liskovsoft.youtubeapi.innertube.impl

import com.google.gson.Gson
import com.liskovsoft.mediaserviceinterfaces.data.MediaFormat
import com.liskovsoft.sharedutils.TestHelpers
import com.liskovsoft.youtubeapi.innertube.models.PlayerResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaItemFormatInfoImplTest {
    @Test
    fun sabrResponsePreservesFormatMetadataAndPrefersSabr() {
        val formatInfo = MediaItemFormatInfoImpl(
            parsePlayerResponse("player/web/2025.11.10_player_sabr_only.json")
        )
        val audioFormat = formatInfo.getAdaptiveFormats()
            ?.firstOrNull { it.getAudioTrackId() != null }

        assertTrue(formatInfo.containsSabrFormats())
        assertFalse(formatInfo.containsDashFormats())
        assertNotNull(audioFormat)
        assertNotNull(audioFormat?.getXtags())
        assertNotNull(audioFormat?.getAudioTrackId())
    }

    @Test
    fun responseWithoutSabrEndpointRetainsDashFallback() {
        val response = parsePlayerResponse("player/web/2025.11.10_player_regular.json")
        val dashFormat = response.streamingData?.adaptiveFormats
            ?.first { it.mimeType?.startsWith("video/") == true }
            ?.copy(
                url = "https://example.com/videoplayback",
                cipher = null,
                signatureCipher = null
            )
        val withoutSabrEndpoint = response.copy(
            streamingData = response.streamingData?.copy(
                adaptiveFormats = listOfNotNull(dashFormat),
                serverAbrStreamingUrl = null
            )
        )
        val formatInfo = MediaItemFormatInfoImpl(withoutSabrEndpoint)

        assertFalse(formatInfo.containsSabrFormats())
        assertTrue(formatInfo.containsDashFormats())
        assertEquals(MediaFormat.FORMAT_TYPE_DASH, formatInfo.getAdaptiveFormats()?.first()?.getFormatType())
    }

    @Test
    fun responseWithoutUstreamerConfigRetainsDashFallback() {
        val response = parsePlayerResponse("player/web/2025.11.10_player_regular.json")
        val dashFormat = response.streamingData?.adaptiveFormats
            ?.first { it.mimeType?.startsWith("video/") == true }
            ?.copy(
                url = "https://example.com/videoplayback",
                cipher = null,
                signatureCipher = null
            )
        val withoutUstreamerConfig = response.copy(
            streamingData = response.streamingData?.copy(
                adaptiveFormats = listOfNotNull(dashFormat),
                serverAbrStreamingUrl = "https://example.com/sabr"
            ),
            playerConfig = response.playerConfig?.copy(
                mediaCommonConfig = response.playerConfig.mediaCommonConfig?.copy(
                    mediaUstreamerRequestConfig = null
                )
            )
        )
        val formatInfo = MediaItemFormatInfoImpl(withoutUstreamerConfig)

        assertFalse(formatInfo.containsSabrFormats())
        assertTrue(formatInfo.containsDashFormats())
        assertEquals(MediaFormat.FORMAT_TYPE_DASH, formatInfo.getAdaptiveFormats()?.first()?.getFormatType())
    }

    @Test
    fun aRealResponseAtTheTargetIsNotTurnedDown() {
        // loudnessDb -0.69, trackAbsoluteLoudnessLkfs -14.69, loudnessTargetLkfs -14
        val formatInfo = MediaItemFormatInfoImpl(parsePlayerResponse("player/web/2025.11.10_player_regular.json"))

        assertEquals(1.0f, formatInfo.getVolumeLevel(), 0.001f)
    }

    @Test
    fun aLoudTrackIsBroughtDownToTheTargetOfTheResponse() {
        val formatInfo = MediaItemFormatInfoImpl(withAudioConfig(PlayerResult.PlayerConfig.AudioConfig(-5f, -9f, -14f)))

        assertEquals(0.562f, formatInfo.getVolumeLevel(), 0.001f)
    }

    @Test
    fun withoutAbsoluteLoudnessTheRelativeOneIsUsed() {
        val formatInfo = MediaItemFormatInfoImpl(withAudioConfig(PlayerResult.PlayerConfig.AudioConfig(5f, null, null)))

        assertEquals(0.562f, formatInfo.getVolumeLevel(), 0.001f)
    }

    @Test
    fun withoutAudioConfigTheVolumeIsLeftAsIs() {
        val formatInfo = MediaItemFormatInfoImpl(withAudioConfig(null))

        assertEquals(1.0f, formatInfo.getVolumeLevel(), 0.001f)
    }

    private fun withAudioConfig(audioConfig: PlayerResult.PlayerConfig.AudioConfig?): PlayerResult {
        val response = parsePlayerResponse("player/web/2025.11.10_player_regular.json")
        return response.copy(playerConfig = response.playerConfig?.copy(audioConfig = audioConfig))
    }

    private fun parsePlayerResponse(path: String) =
        Gson().fromJson(TestHelpers.readResource(path), PlayerResult::class.java)
}
