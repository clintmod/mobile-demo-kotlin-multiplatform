package com.clintmod.mobiledemo.kmp

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.offsetIn

/** Which build this is, from the values the pipeline passes to Gradle and Xcode. */
data class BuildInfo(val version: String, val number: Long, val commit: String) {
    /** Only the pipeline passes a commit. */
    val isLocal: Boolean get() = commit.isEmpty()

    /** When it was built, in the phone's own time zone. */
    val builtAt: String get() = builtAt(TimeZoneContext.System.currentTimeZone(), Clock.System.now())

    val shortCommit: String get() = commit.take(7)

    /**
     * The pipeline uses the time of the build as its number, in seconds since 1970. Another kind of
     * number, like 42 or 2026122301, would turn into a date that's wrong, so don't show one.
     */
    internal fun builtAt(timeZone: TimeZone, now: Instant): String {
        val time = Instant.fromEpochSeconds(number)
        if (time < firstPossibleBuild || time > now) return "Unknown"
        return time.format(readable, time.offsetIn(timeZone))
    }
}

/** Older than any build of this app. */
private val firstPossibleBuild = Instant.parse("2020-01-01T00:00:00Z")

/** Like "21 Sep 2026, 14:13 (UTC+00:00)". */
private val readable = DateTimeComponents.Format {
    day(Padding.NONE)
    char(' ')
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    year()
    chars(", ")
    hour()
    char(':')
    minute()
    chars(" (UTC")
    offsetHours()
    char(':')
    offsetMinutesOfHour()
    char(')')
}
