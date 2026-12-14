// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import com.intellij.openapi.components.service
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.ui.DialogPanel
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.SimpleListCellRenderer
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.bindIntValue
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import javax.swing.JEditorPane

class BuddyConfigurable : BoundConfigurable("Code Buddy") {
    private var scanSummaryPane: JEditorPane? = null

    override fun createPanel(): DialogPanel {
        val options = BuddySettings.options()
        return panel {
            row {
                checkBox("Show the buddy").bindSelected(options::visible)
            }
            row("Skin:") {
                comboBox(BuddySkin.entries, SimpleListCellRenderer.create("") { it.displayName })
                    .bindItem({ options.skin }, { options.skin = it ?: BuddySkin.DEFAULT })
            }
            row("Size:") {
                spinner(MIN_SIZE_DIP..MAX_SIZE_DIP, 8).bindIntValue(options::sizeDip)
            }
            row("Custom skins folder:") {
                val field =
                    TextFieldWithBrowseButton().apply {
                        addBrowseFolderListener(
                            null,
                            FileChooserDescriptorFactory
                                .createSingleFolderDescriptor()
                                .withTitle("Custom Skins Folder"),
                        )
                    }
                cell(field)
                    .align(AlignX.FILL)
                    .bindText({ options.customSkinsFolder.orEmpty() }, { options.customSkinsFolder = it.trim() })
                    .comment(
                        "Each subfolder with idle, running, debugging, paused, tap1 and tap2 " +
                            ".svg files becomes a skin. Press Apply to rescan.",
                    )
            }
            row {
                scanSummaryPane = comment(scanSummary(service<CustomSkinService>().lastScan)).component
            }
            row {
                button("Reset Position") {
                    options.xDip = -1
                    options.yDip = -1
                    BuddyOverlay.refreshAll()
                }
            }
        }
    }

    override fun apply() {
        super.apply()
        BuddyOverlay.refreshAll()
    }
}
