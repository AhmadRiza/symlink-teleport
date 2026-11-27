package com.ahmadriza.symlinkteleport

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel

class SymlinkTeleportConfigurable(private val project: Project) : Configurable {

    private val submodulesDirField = JBTextField()
    private val extraSearchRootsArea = JBTextArea(5, 40)

    override fun getDisplayName(): String = "Symlink Teleport"

    override fun createComponent(): JComponent {
        val settings = SymlinkTeleportSettings.getInstance(project)
        submodulesDirField.text = settings.submodulesDirName
        extraSearchRootsArea.text = settings.extraSearchRootsRaw

        return FormBuilder.createFormBuilder()
            .addLabeledComponent("Submodules directory name:", submodulesDirField)
            .addLabeledComponent(
                "Additional directories to search for synced symlinks (one absolute path per line):",
                JBScrollPane(extraSearchRootsArea),
            )
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    override fun isModified(): Boolean {
        val settings = SymlinkTeleportSettings.getInstance(project)
        return submodulesDirField.text.trim() != settings.submodulesDirName ||
            extraSearchRootsArea.text != settings.extraSearchRootsRaw
    }

    override fun apply() {
        val settings = SymlinkTeleportSettings.getInstance(project)
        settings.submodulesDirName = submodulesDirField.text
        settings.extraSearchRootsRaw = extraSearchRootsArea.text
    }

    override fun reset() {
        val settings = SymlinkTeleportSettings.getInstance(project)
        submodulesDirField.text = settings.submodulesDirName
        extraSearchRootsArea.text = settings.extraSearchRootsRaw
    }
}
