package com.starter.template

import com.starter.template.data.update.parseGithubRelease
import com.starter.template.domain.update.UPDATE_CHECK_THROTTLE_MS
import com.starter.template.domain.update.compareVersions
import com.starter.template.domain.update.isNewerVersion
import com.starter.template.domain.update.normalizeVersionTag
import com.starter.template.domain.update.shouldCheckForUpdates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateTest {
    @Test
    fun semverTagsCompareAgainstTheInstalledVersion() {
        assertEquals("0.1.0", normalizeVersionTag("v0.1.0"))
        assertEquals("0.1.0", normalizeVersionTag("V0.1.0"))
        assertTrue(isNewerVersion("v0.1.1", "0.1.0"))
        assertTrue(isNewerVersion("0.10.0", "0.9.0"))
        assertEquals(0, compareVersions("v0.1.0", "0.1.0"))
        assertFalse(isNewerVersion("v0.1.0", "0.1.0"))
        assertFalse(isNewerVersion("v0.0.9", "0.1.0"))
        assertFalse(isNewerVersion("not-a-version", "0.1.0"))
    }

    @Test
    fun githubReleaseParserTakesTheFirstApkAsset() {
        val release = parseGithubRelease(
            """
            {
              "tag_name": "v0.1.1",
              "body": "Adds the in-app updater.",
              "assets": [
                {"name": "notes.txt", "browser_download_url": "https://example.test/notes.txt", "size": 12},
                {"name": "lup-rentals-0.1.1.apk", "browser_download_url": "https://example.test/lup-rentals-0.1.1.apk", "size": 18457598},
                {"name": "other.apk", "browser_download_url": "https://example.test/other.apk", "size": 10}
              ]
            }
            """.trimIndent(),
        )
        assertEquals("0.1.1", release!!.versionName)
        assertEquals("v0.1.1", release.tagName)
        assertEquals("https://example.test/lup-rentals-0.1.1.apk", release.apkUrl)
        assertEquals(18457598L, release.apkSize)
        assertEquals("Adds the in-app updater.", release.notes)
        assertNull(
            parseGithubRelease(
                """{"tag_name":"v0.1.1","assets":[{"name":"notes.txt","browser_download_url":"https://example.test/notes.txt","size":12}]}""",
            ),
        )
    }

    @Test
    fun automaticUpdateChecksWaitThirtyMinutes() {
        val now = 1_000_000L
        assertTrue(shouldCheckForUpdates(null, now, force = false))
        assertFalse(shouldCheckForUpdates(now - 10 * 60 * 1000L, now, force = false))
        assertTrue(shouldCheckForUpdates(now - UPDATE_CHECK_THROTTLE_MS, now, force = false))
        assertTrue(shouldCheckForUpdates(now - 1_000L, now, force = true))
        assertEquals(30L * 60L * 1000L, UPDATE_CHECK_THROTTLE_MS)
    }
}
