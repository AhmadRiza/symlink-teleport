package com.ahmadriza.symlinkteleport

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project

@State(name = "SymlinkTeleportSettings", storages = [Storage("symlinkTeleport.xml")])
@Service(Service.Level.PROJECT)
class SymlinkTeleportSettings : PersistentStateComponent<SymlinkTeleportSettings.State> {

    class State {
        var submodulesDirName: String = SymlinkResolver.DEFAULT_SUBMODULES_DIR
        var extraSearchRootsRaw: String = ""
    }

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    var submodulesDirName: String
        get() = state.submodulesDirName.ifBlank { SymlinkResolver.DEFAULT_SUBMODULES_DIR }
        set(value) {
            state.submodulesDirName = value.trim().ifBlank { SymlinkResolver.DEFAULT_SUBMODULES_DIR }
        }

    /** Extra directories (besides the project root) to search for the synced symlink in. */
    var extraSearchRootsRaw: String
        get() = state.extraSearchRootsRaw
        set(value) {
            state.extraSearchRootsRaw = value
        }

    val extraSearchRoots: List<String>
        get() = state.extraSearchRootsRaw.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()

    companion object {
        fun getInstance(project: Project): SymlinkTeleportSettings = project.service()
    }
}
