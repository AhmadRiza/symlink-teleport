package com.ahmadriza.symlinkteleport

import java.nio.file.Files
import java.nio.file.Path

/**
 * Some projects vendor code as a git submodule under `<root>/<submodulesDir>/<name>/...`,
 * and expose each module to the IDE through a symlink at the top level
 * (e.g. `<root>/core/ui` -> `<root>/submodules/shared/core/ui`). Git tooling (and "Jump to
 * Source" from the changelist) resolves a changed file to its real path inside
 * `<submodulesDir>/<name>/...`, which sits outside every content root the IDE actually
 * indexed, so that copy has no autocomplete or references. This finds the symlinked copy.
 */
object SymlinkResolver {

    const val DEFAULT_SUBMODULES_DIR = "submodules"

    /** Convenience overload for a single search root (the common case: just the project root). */
    fun findSyncedPath(searchRoot: Path, file: Path, submodulesDir: String = DEFAULT_SUBMODULES_DIR): Path? =
        findSyncedPath(listOf(searchRoot), file, submodulesDir)

    /**
     * [searchRoots] are tried in order (typically the project root, then any extra
     * user-configured directories) since the synced symlink doesn't have to live under the
     * project root either — e.g. it may sit in a sibling checkout or another content root.
     */
    fun findSyncedPath(searchRoots: List<Path>, file: Path, submodulesDir: String = DEFAULT_SUBMODULES_DIR): Path? {
        val real = runCatching { file.toRealPath() }.getOrNull() ?: return null

        // Locate the "<submodulesDir>/<name>" anchor in the file's own absolute path,
        // rather than in its path relative to a search root: the submodule directory may
        // sit above, beside, or inside any given root (e.g. when the IDE project root is
        // itself a subfolder of the checkout), so it isn't necessarily a child of it the
        // way a synced symlink (which must sit under one of the search roots) is.
        val realParts = (0 until real.nameCount).map { real.getName(it).toString() }
        val submodulesIdx = realParts.indexOf(submodulesDir)
        // need at least <submodulesDir>/<name>/<something>
        if (submodulesIdx < 0 || submodulesIdx + 2 >= realParts.size) return null

        val afterSubmoduleName = realParts.subList(submodulesIdx + 2, realParts.size)
        val submoduleRoot = (real.root ?: return null).resolve(real.subpath(0, submodulesIdx + 2))

        for (searchRoot in searchRoots) {
            val root = runCatching { searchRoot.toRealPath() }.getOrNull() ?: continue

            // Walk from the most specific (longest) prefix down to the shallowest, so a
            // deeper symlink wins over a parent one if both happen to exist.
            for (len in afterSubmoduleName.size downTo 1) {
                val prefix = afterSubmoduleName.subList(0, len)

                var candidateLink = root
                for (segment in prefix) candidateLink = candidateLink.resolve(segment)
                if (!Files.isSymbolicLink(candidateLink)) continue

                var expectedTarget = submoduleRoot
                for (segment in prefix) expectedTarget = expectedTarget.resolve(segment)

                val candidateReal = runCatching { candidateLink.toRealPath() }.getOrNull() ?: continue
                val expectedReal = runCatching { expectedTarget.toRealPath() }.getOrNull() ?: continue
                if (candidateReal != expectedReal) continue

                var result = candidateLink
                for (segment in afterSubmoduleName.subList(len, afterSubmoduleName.size)) {
                    result = result.resolve(segment)
                }
                if (Files.exists(result)) return result
            }
        }

        return null
    }
}
