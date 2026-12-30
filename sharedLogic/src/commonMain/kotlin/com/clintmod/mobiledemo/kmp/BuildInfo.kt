package com.clintmod.mobiledemo.kmp

import kotlin.time.Instant

/** Which build this is, from the values the pipeline passes to Gradle and Xcode. */
data class BuildInfo(val version: String, val number: Long, val commit: String) {
    /** Only the pipeline passes a commit. */
    val isLocal: Boolean get() = commit.isEmpty()

    /** The build number is the time of the build, in seconds since 1970. */
    val builtAt: String get() = Instant.fromEpochSeconds(number).toString()

    val shortCommit: String get() = commit.take(7)
}
