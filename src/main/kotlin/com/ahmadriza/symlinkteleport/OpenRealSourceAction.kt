package com.ahmadriza.symlinkteleport

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import java.nio.file.Path
import java.nio.file.Paths

/** The reverse of [OpenSyncedSourceAction]: jumps from a synced path back to the real file it's symlinked to. */
class OpenRealSourceAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = resolveRealFile(e) != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val realFile = resolveRealFile(e) ?: return
        FileEditorManager.getInstance(project).openFile(realFile, true)
    }

    private fun resolveRealFile(e: AnActionEvent): VirtualFile? {
        val project = e.project ?: return null
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
            ?: e.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY)?.firstOrNull()
            ?: return null
        if (file.isDirectory) return null

        val nominal = runCatching { Paths.get(file.path) }.getOrNull() ?: return null
        val submodulesDir = SymlinkTeleportSettings.getInstance(project).submodulesDirName

        // Already viewing the real file directly (no symlink hop needed).
        if (submodulesDir in nominal.nameParts()) return null

        val real = runCatching { nominal.toRealPath() }.getOrNull() ?: return null
        // Only treat this as "the" symlink hop if it actually lands inside the submodules
        // tree; an unrelated ancestor symlink (e.g. macOS's /tmp -> /private/tmp) would
        // otherwise make toRealPath() differ from nominal for practically every file.
        if (submodulesDir !in real.nameParts()) return null

        return LocalFileSystem.getInstance().refreshAndFindFileByNioFile(real)
    }

    private fun Path.nameParts(): List<String> = (0 until nameCount).map { getName(it).toString() }
}
