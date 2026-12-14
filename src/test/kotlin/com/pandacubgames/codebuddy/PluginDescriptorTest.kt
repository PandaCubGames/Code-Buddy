// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginDescriptorTest {
    private fun descriptor(): String {
        val stream = PluginDescriptorTest::class.java.getResourceAsStream("/META-INF/plugin.xml")
        assertNotNull("plugin.xml not on the classpath", stream)
        return stream!!.use { it.readBytes().decodeToString() }
    }

    @Test
    fun `plugin descriptor has no dependency on review plugins`() {
        val depends = Regex("<depends[^>]*>([^<]*)</depends>").findAll(descriptor()).map { it.groupValues[1] }
        assertFalse(depends.any { "org.jetbrains.plugins.github" in it })
        assertFalse(depends.any { "org.jetbrains.plugins.gitlab" in it })
    }

    @Test
    fun `plugin descriptor registers the review editor listener`() {
        assertTrue(descriptor().contains("com.pandacubgames.codebuddy.ReviewEditorListener"))
    }

    @Test
    fun `plugin descriptor registers no tool window listener`() {
        assertFalse(descriptor().contains("ToolWindowManagerListener"))
    }
}
