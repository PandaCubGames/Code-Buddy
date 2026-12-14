// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import java.io.IOException
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.Path

/** A subfolder that could not become a skin, and why. */
data class SkippedSkin(
    val folderName: String,
    val reason: String,
)

/** What one scan of the custom skins folder found. */
data class ScanResult(
    val skins: List<SkinChoice.Custom>,
    val skipped: List<SkippedSkin>,
    /** null when the folder was read fine or the setting is blank. */
    val problem: String?,
)

/**
 * Finds custom skins: each direct subfolder of the chosen folder that holds every
 * frame in [ALL_FRAMES] as `<frame>.svg`, within the safety limits. Pure `java.nio.file`
 * logic, so it is unit-tested without an IDE.
 */
object CustomSkinScanner {
    /** A frame file larger than this is refused: it would be parsed on the UI thread. */
    const val MAX_FRAME_BYTES = 1L shl 20

    /** Only this many subfolders are looked at, sorted by name, so a huge folder stays cheap. */
    const val MAX_SUBFOLDERS = 200

    /** An `href` or `url(` pointing at the web or another file; such frames are refused. */
    private val EXTERNAL_REFERENCE = Regex("""(?i)(href\s*=\s*["']|url\(\s*["']?)\s*(https?|ftp|file):""")

    /** Scans [folder]. Never throws: an unreadable folder becomes [ScanResult.problem]. */
    fun scan(folder: String?): ScanResult {
        if (folder.isNullOrBlank()) return ScanResult(emptyList(), emptyList(), null)
        val path =
            try {
                Path.of(folder.trim())
            } catch (_: InvalidPathException) {
                return ScanResult(emptyList(), emptyList(), "Folder not found")
            }
        return try {
            when {
                !Files.exists(path) -> ScanResult(emptyList(), emptyList(), "Folder not found")
                !Files.isDirectory(path) -> ScanResult(emptyList(), emptyList(), "Not a folder")
                else -> scanFolder(path)
            }
        } catch (_: IOException) {
            ScanResult(emptyList(), emptyList(), "Can't read the folder")
        } catch (_: SecurityException) {
            ScanResult(emptyList(), emptyList(), "Can't read the folder")
        }
    }

    private fun scanFolder(path: Path): ScanResult {
        val subfolders =
            Files.newDirectoryStream(path).use { children ->
                children
                    .filter { !it.fileName.toString().startsWith(".") && Files.isDirectory(it) }
                    .sortedBy { it.fileName.toString() }
                    .take(MAX_SUBFOLDERS)
            }
        val skins = mutableListOf<SkinChoice.Custom>()
        val skipped = mutableListOf<SkippedSkin>()
        for (dir in subfolders) {
            val name = dir.fileName.toString()
            val reason = checkFrames(dir)
            if (reason == null) skins.add(SkinChoice.Custom(name, dir)) else skipped.add(SkippedSkin(name, reason))
        }
        return ScanResult(
            skins.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.folderName }),
            skipped.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.folderName }),
            null,
        )
    }

    /** The reason [dir] is not a skin, or null when every frame is there and safe. */
    private fun checkFrames(dir: Path): String? {
        val missing = ALL_FRAMES.filter { !Files.isRegularFile(dir.resolve("$it.svg")) }
        if (missing.isNotEmpty()) return "Missing: ${missing.joinToString(", ") { "$it.svg" }}"
        for (frame in ALL_FRAMES) {
            val file = dir.resolve("$frame.svg")
            if (Files.size(file) > MAX_FRAME_BYTES) return "Too large: $frame.svg"
            val text = String(Files.readAllBytes(file), Charsets.UTF_8)
            if (EXTERNAL_REFERENCE.containsMatchIn(text)) return "External reference: $frame.svg"
        }
        return null
    }
}

/** One line for the settings page describing [result]. */
fun scanSummary(result: ScanResult): String {
    result.problem?.let { return it }
    if (result.skins.isEmpty() && result.skipped.isEmpty()) return ""
    val found = "Found ${result.skins.size} skin(s)."
    if (result.skipped.isEmpty()) return found
    return found + " Skipped: " + result.skipped.joinToString("; ") { "${it.folderName} (${it.reason})" }
}
