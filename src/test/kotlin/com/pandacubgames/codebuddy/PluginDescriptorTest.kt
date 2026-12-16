// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

private val DEPENDS = Regex("""<depends([^>]*)>([^<]*)</depends>""")

class PluginDescriptorTest {
    private fun descriptor(name: String): String {
        val stream = PluginDescriptorTest::class.java.getResourceAsStream("/META-INF/$name")
        assertNotNull("$name not on the classpath", stream)
        return stream!!.use { it.readBytes().decodeToString() }
    }

    @Test
    fun `only the platform module is a required dependency`() {
        val required =
            DEPENDS
                .findAll(descriptor("plugin.xml"))
                .filter { "optional" !in it.groupValues[1] }
                .map { it.groupValues[2].trim() }
                .toList()
        assertEquals(listOf("com.intellij.modules.platform"), required)
    }

    @Test
    fun `vcs and git are optional with their own config files`() {
        val optional =
            DEPENDS
                .findAll(descriptor("plugin.xml"))
                .filter { """optional="true"""" in it.groupValues[1] }
                .associate { it.groupValues[2].trim() to it.groupValues[1] }
        assertTrue("""config-file="codebuddy-vcs.xml"""" in optional.getValue("com.intellij.modules.vcs"))
        assertTrue("""config-file="codebuddy-git.xml"""" in optional.getValue("Git4Idea"))
    }

    @Test
    fun `commit handler is registered only in the vcs config file`() {
        assertTrue("""checkinHandlerFactory""" in descriptor("codebuddy-vcs.xml"))
        assertFalse("""checkinHandlerFactory""" in descriptor("plugin.xml"))
        assertFalse("""checkinHandlerFactory""" in descriptor("codebuddy-git.xml"))
    }

    @Test
    fun `push listener is registered only in the git config file`() {
        assertTrue("PushReactionListener" in descriptor("codebuddy-git.xml"))
        assertFalse("PushReactionListener" in descriptor("plugin.xml"))
        assertFalse("PushReactionListener" in descriptor("codebuddy-vcs.xml"))
    }
}
