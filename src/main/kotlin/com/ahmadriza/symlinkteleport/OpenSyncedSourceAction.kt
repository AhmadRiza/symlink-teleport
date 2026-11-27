package com.ahmadriza.symlinkteleport

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import java.nio.file.Paths

class OpenSyncedSourceAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = resolveSyncedFile(e) != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val syncedFile = resolveSyncedFile(e) ?: return
        FileEditorManager.getInstance(project).openFile(syncedFile, true)
    }

    private fun resolveSyncedFile(e: AnActionEvent): VirtualFile? {
        val project = e.project ?: return null
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
            ?: e.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY)?.firstOrNull()
            ?: return null
        return resolveSyncedFile(project, file)
    }

    companion object {
        fun resolveSyncedFile(project: Project, file: VirtualFile): VirtualFile? {
            val basePath = project.basePath ?: return null
            val settings = SymlinkTeleportSettings.getInstance(project)
            val searchRoots = listOf(Paths.get(basePath)) + settings.extraSearchRoots.map { Paths.get(it) }
            val syncedPath = SymlinkResolver.findSyncedPath(searchRoots, Paths.get(file.path), settings.submodulesDirName)
                ?: return null
            return LocalFileSystem.getInstance().refreshAndFindFileByNioFile(syncedPath)
        }
    }
}
