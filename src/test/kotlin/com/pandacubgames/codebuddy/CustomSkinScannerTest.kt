// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path

private const val MINIMAL_SVG = """<svg xmlns="http://www.w3.org/2000/svg"/>"""

class CustomSkinScannerTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun root(): String = tmp.root.path

    /** Creates `<root>/<name>` with every frame, then lets [adjust] break it. */
    private fun skinFolder(
        name: String,
        adjust: (Path) -> Unit = {},
    ): Path {
        val dir = tmp.newFolder(name).toPath()
        for (frame in ALL_FRAMES) Files.writeString(dir.resolve("$frame.svg"), MINIMAL_SVG)
        adjust(dir)
        return dir
    }

    @Test
    fun `blank setting finds nothing and reports no problem`() {
        for (setting in listOf(null, "", "   ")) {
            val result = CustomSkinScanner.scan(setting)
            assertEquals(emptyList<SkinChoice.Custom>(), result.skins)
            assertEquals(emptyList<SkippedSkin>(), result.skipped)
            assertNull(result.problem)
            assertEquals("", scanSummary(result))
        }
    }

    @Test
    fun `missing folder reports folder not found`() {
        val result = CustomSkinScanner.scan("${root()}/no-such-folder")
        assertEquals(emptyList<SkinChoice.Custom>(), result.skins)
        assertEquals("Folder not found", result.problem)
    }

    @Test
    fun `file path reports not a folder`() {
        val file = tmp.newFile("notes.txt")
        val result = CustomSkinScanner.scan(file.path)
        assertEquals(emptyList<SkinChoice.Custom>(), result.skins)
        assertEquals("Not a folder", result.problem)
    }

    @Test
    fun `complete subfolder becomes a skin`() {
        val dir = skinFolder("robot")
        val result = CustomSkinScanner.scan(root())
        assertEquals(listOf(SkinChoice.Custom("robot", dir)), result.skins)
        assertEquals(emptyList<SkippedSkin>(), result.skipped)
        assertNull(result.problem)
    }

    @Test
    fun `extra files are ignored`() {
        skinFolder("robot") { dir ->
            Files.writeString(dir.resolve("README.txt"), "about this skin")
            Files.writeString(dir.resolve("preview.png"), "not really a png")
        }
        val result = CustomSkinScanner.scan(root())
        assertEquals(listOf("robot"), result.skins.map { it.folderName })
        assertEquals(emptyList<SkippedSkin>(), result.skipped)
    }

    @Test
    fun `missing frames are listed in frame order`() {
        skinFolder("ghost") { dir ->
            Files.delete(dir.resolve("paused.svg"))
            Files.delete(dir.resolve("idle.svg"))
        }
        val result = CustomSkinScanner.scan(root())
        assertEquals(emptyList<SkinChoice.Custom>(), result.skins)
        assertEquals(listOf(SkippedSkin("ghost", "Missing: idle.svg, paused.svg")), result.skipped)
    }

    @Test
    fun `oversized frame is skipped`() {
        skinFolder("blimp") { dir ->
            Files.write(dir.resolve("idle.svg"), ByteArray((CustomSkinScanner.MAX_FRAME_BYTES + 1).toInt()))
        }
        val result = CustomSkinScanner.scan(root())
        assertEquals(listOf(SkippedSkin("blimp", "Too large: idle.svg")), result.skipped)
    }

    @Test
    fun `external href is skipped`() {
        skinFolder("phisher") { dir ->
            Files.writeString(
                dir.resolve("tap1.svg"),
                """<svg xmlns="http://www.w3.org/2000/svg"><image href="https://example.com/a.png"/></svg>""",
            )
        }
        val result = CustomSkinScanner.scan(root())
        assertEquals(listOf(SkippedSkin("phisher", "External reference: tap1.svg")), result.skipped)
    }

    @Test
    fun `external css url is skipped`() {
        skinFolder("styler") { dir ->
            Files.writeString(
                dir.resolve("running.svg"),
                """<svg xmlns="http://www.w3.org/2000/svg"><style>.a { fill: url("http://example.com/x.png"); }</style></svg>""",
            )
        }
        val result = CustomSkinScanner.scan(root())
        assertEquals(listOf(SkippedSkin("styler", "External reference: running.svg")), result.skipped)
    }

    @Test
    fun `svg namespace url is not treated as external`() {
        skinFolder("normal")
        val result = CustomSkinScanner.scan(root())
        assertEquals(listOf("normal"), result.skins.map { it.folderName })
        assertEquals(emptyList<SkippedSkin>(), result.skipped)
    }

    @Test
    fun `hidden folders and loose files are ignored`() {
        skinFolder(".cache")
        Files.writeString(tmp.root.toPath().resolve("notes.txt"), "just a file")
        val result = CustomSkinScanner.scan(root())
        assertEquals(emptyList<SkinChoice.Custom>(), result.skins)
        assertEquals(emptyList<SkippedSkin>(), result.skipped)
        assertNull(result.problem)
    }

    @Test
    fun `skins are sorted case-insensitively`() {
        skinFolder("zebra")
        skinFolder("Alpaca")
        skinFolder("cat")
        val result = CustomSkinScanner.scan(root())
        assertEquals(listOf("Alpaca", "cat", "zebra"), result.skins.map { it.folderName })
    }

    @Test
    fun `only the first 200 subfolders are scanned`() {
        for (i in 0..CustomSkinScanner.MAX_SUBFOLDERS) {
            tmp.newFolder("empty-%03d".format(i))
        }
        val result = CustomSkinScanner.scan(root())
        assertEquals(CustomSkinScanner.MAX_SUBFOLDERS, result.skipped.size)
        assertTrue(result.skipped.none { it.folderName == "empty-200" })
    }

    @Test
    fun `summary lists found and skipped skins`() {
        val result =
            ScanResult(
                skins =
                    listOf(
                        SkinChoice.Custom("cat", Path.of("cat")),
                        SkinChoice.Custom("robot", Path.of("robot")),
                    ),
                skipped =
                    listOf(
                        SkippedSkin("blimp", "Too large: idle.svg"),
                        SkippedSkin("ghost", "Missing: paused.svg"),
                    ),
                problem = null,
            )
        assertEquals(
            "Found 2 skin(s). Skipped: blimp (Too large: idle.svg); ghost (Missing: paused.svg)",
            scanSummary(result),
        )
        assertEquals("Found 2 skin(s).", scanSummary(result.copy(skipped = emptyList())))
    }

    @Test
    fun `summary shows the problem`() {
        assertEquals(
            "Folder not found",
            scanSummary(ScanResult(emptyList(), emptyList(), "Folder not found")),
        )
    }
}
