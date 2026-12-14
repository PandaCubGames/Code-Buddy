// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import com.intellij.openapi.components.service
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.ui.DialogPanel
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.CollectionComboBoxModel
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
    private var skinModel: CollectionComboBoxModel<SkinChoice>? = null

    override fun createPanel(): DialogPanel {
        val options = BuddySettings.options()
        val customSkins = service<CustomSkinService>()
        return panel {
            row {
                checkBox("Show the buddy").bindSelected(options::visible)
            }
            row("Skin:") {
                val model = CollectionComboBoxModel<SkinChoice>(SkinChoices.all(customSkins.skins).toMutableList())
                skinModel = model
                comboBox(model, SimpleListCellRenderer.create("") { it.displayName })
                    .bindItem(
                        { SkinChoices.resolve(options.skinId, customSkins.skins) },
                        { options.skinId = (it ?: SkinChoice.BuiltIn(BuddySkin.DEFAULT)).id },
                    )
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
        val newScan = service<CustomSkinService>().rescan()
        val options = BuddySettings.options()
        skinModel?.let { model ->
            model.replaceAll(SkinChoices.all(newScan.skins))
            model.selectedItem = SkinChoices.resolve(options.skinId, newScan.skins)
        }
        scanSummaryPane?.text = scanSummary(newScan)
        BuddyOverlay.refreshAll()
    }
}
