package uz.vohid.vport

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.vohid.vport.data.Quality
import uz.vohid.vport.download.DownloadItem
import uz.vohid.vport.download.EngineArgs
import uz.vohid.vport.download.Status
import uz.vohid.vport.download.checksumFor
import uz.vohid.vport.download.shouldDiscardTemp

class AuditFixesTest {
    private val item = DownloadItem(
        id = "1", url = "https://example.com/v", title = "t", thumbnail = null,
        uploader = null, quality = Quality.BEST, playlist = false,
    )

    @Test
    fun pausedDownload_keepsPartialFiles() {
        assertFalse(shouldDiscardTemp(item.copy(status = Status.CANCELED, paused = true)))
        assertFalse(shouldDiscardTemp(item.copy(status = Status.FAILED)))
        assertFalse(shouldDiscardTemp(item.copy(status = Status.QUEUED)))
        assertTrue(shouldDiscardTemp(item.copy(status = Status.CANCELED)))
        assertTrue(shouldDiscardTemp(item.copy(status = Status.DONE)))
        assertTrue(shouldDiscardTemp(null))
    }

    @Test
    fun blockedArgs_coverAbbreviationsAndAttachedValues() {
        assertEquals(listOf("--exe", "-o/sdcard/x", "--netrc-cmd"), EngineArgs.blocked(listOf("--exe", "-o/sdcard/x", "--netrc-cmd=ls")))
        assertTrue(EngineArgs.blocked(listOf("--netrc", "--print", "--no-mtime", "-x")).isEmpty())
    }

    @Test
    fun checksumFor_picksExactName() {
        val sums = "aaa  yt-dlp.exe\nbbb  yt-dlp\nccc  yt-dlp_linux\n"
        assertEquals("bbb", checksumFor(sums, "yt-dlp"))
        assertNull(checksumFor(sums, "missing"))
    }
}
