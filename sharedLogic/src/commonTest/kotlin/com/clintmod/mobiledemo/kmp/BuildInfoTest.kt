package com.clintmod.mobiledemo.kmp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZoneContext

class BuildInfoTest {
    private val now = Instant.parse("2026-12-30T12:00:00Z")

    private fun builtAt(number: Long, timeZone: String = "UTC") =
        BuildInfo("1.2.3", number, "abcdef1234567890").builtAt(TimeZoneContext.System.get(timeZone), now)

    @Test
    fun aBuildWithACommitCameFromThePipeline() {
        assertFalse(BuildInfo("1.2.3", 1790000000, "abcdef1234567890").isLocal)
    }

    @Test
    fun aBuildWithoutACommitIsLocal() {
        assertTrue(BuildInfo("0.0.0", 1, "").isLocal)
    }

    @Test
    fun theCommitIsCutToSevenCharacters() {
        assertEquals("abcdef1", BuildInfo("1.2.3", 1790000000, "abcdef1234567890").shortCommit)
    }

    @Test
    fun aCommitThatIsAlreadyShortStaysAsItIs() {
        assertEquals("abc", BuildInfo("1.2.3", 1790000000, "abc").shortCommit)
        assertEquals("", BuildInfo("1.2.3", 1790000000, "").shortCommit)
    }

    @Test
    fun theBuildTimeComesFromTheBuildNumber() {
        assertEquals("21 Sep 2026, 14:13 (UTC+00:00)", builtAt(1790000000))
    }

    @Test
    fun theBuildTimeIsInTheTimeZoneOfThePhone() {
        assertEquals("21 Sep 2026, 19:43 (UTC+05:30)", builtAt(1790000000, "Asia/Kolkata"))
    }

    @Test
    fun theBuildTimeFollowsDaylightSaving() {
        assertEquals("1 Jul 2026, 08:00 (UTC-04:00)", builtAt(1782907200, "America/New_York"))
        assertEquals("1 Dec 2026, 07:00 (UTC-05:00)", builtAt(1796126400, "America/New_York"))
    }

    @Test
    fun theDayCanDifferFromTheDayInUtc() {
        assertEquals("31 Dec 2025, 19:00 (UTC-05:00)", builtAt(1767225600, "America/New_York"))
    }

    @Test
    fun aNumberThatIsNoTimestampHasNoBuildTime() {
        assertEquals("Unknown", builtAt(0))
        assertEquals("Unknown", builtAt(42))
        assertEquals("Unknown", builtAt(-1))
        assertEquals("Unknown", builtAt(Long.MAX_VALUE))
    }

    @Test
    fun aDateAsTheNumberHasNoBuildTime() {
        assertEquals("Unknown", builtAt(2026122301)) // as a timestamp, that's in 2034
    }

    @Test
    fun aBuildFromThisSecondHasABuildTime() {
        assertEquals("30 Dec 2026, 12:00 (UTC+00:00)", builtAt(now.epochSeconds))
        assertEquals("Unknown", builtAt(now.epochSeconds + 1))
    }

    @Test
    fun theAppsUseTheClockAndTimeZoneOfThePhone() {
        val info = BuildInfo("1.2.3", 1790000000, "abcdef1234567890")
        assertEquals(info.builtAt(TimeZoneContext.System.currentTimeZone(), Clock.System.now()), info.builtAt)
    }
}
