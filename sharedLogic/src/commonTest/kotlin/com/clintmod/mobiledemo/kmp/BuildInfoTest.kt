package com.clintmod.mobiledemo.kmp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BuildInfoTest {
    @Test
    fun showsWhatThePipelinePassed() {
        val info = BuildInfo("1.2.3", 1790000000, "abcdef1234567890")
        assertFalse(info.isLocal)
        assertEquals("2026-09-21T14:13:20Z", info.builtAt)
        assertEquals("abcdef1", info.shortCommit)
    }

    @Test
    fun aBuildWithoutACommitIsLocal() {
        assertTrue(BuildInfo("0.0.0", 1, "").isLocal)
    }
}
