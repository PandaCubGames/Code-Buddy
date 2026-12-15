// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import com.intellij.openapi.components.Service
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Runs [scan] once on demand and again on request, keeping the latest result.
 * Plain Kotlin, so [CustomSkinService]'s behavior is unit-tested without an application.
 */
class ScanOnce(
    private val scan: () -> ScanResult,
) {
    private val ran = AtomicBoolean(false)

    @Volatile
    var last: ScanResult = ScanResult(emptyList(), emptyList(), null)
        private set

    /** Runs the scan the first time only; later calls return the stored result. */
    fun ensure(): ScanResult {
        if (ran.compareAndSet(false, true)) last = scan()
        return last
    }

    /** Runs the scan again and replaces the stored result. */
    fun rerun(): ScanResult {
        ran.set(true)
        last = scan()
        return last
    }
}

/** Holds the latest scan of the custom skins folder for the whole IDE. */
@Service(Service.Level.APP)
class CustomSkinService {
    private val scans = ScanOnce { CustomSkinScanner.scan(BuddySettings.options().customSkinsFolder) }

    val lastScan: ScanResult get() = scans.last

    val skins: List<SkinChoice.Custom> get() = lastScan.skins

    /** Scans the folder from the current settings and replaces [lastScan]. */
    fun rescan(): ScanResult = scans.rerun()

    /** Scans once per IDE session; later calls are free. */
    fun ensureScanned() {
        scans.ensure()
    }
}
