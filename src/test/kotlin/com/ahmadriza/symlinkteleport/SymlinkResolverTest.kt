package com.ahmadriza.symlinkteleport

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SymlinkResolverTest {

    private fun tempProject(): Path = Files.createTempDirectory("symlink-teleport-test")

    @Test
    fun `resolves real submodule file to its symlinked module root`() {
        val root = tempProject()
        val realFile = root.resolve("submodules/shared/core/ui/src/commonMain/kotlin/Foo.kt")
        realFile.parent.createDirectories()
        realFile.writeText("object Foo")

        root.resolve("core").createDirectories()
        Files.createSymbolicLink(root.resolve("core/ui"), root.resolve("submodules/shared/core/ui"))

        val synced = SymlinkResolver.findSyncedPath(root, realFile)

        assertEquals(root.resolve("core/ui/src/commonMain/kotlin/Foo.kt").toRealPath(), synced?.toRealPath())
    }

    @Test
    fun `resolves through a deeper symlinked module root`() {
        val root = tempProject()
        val realFile = root.resolve("submodules/shared/feature/payments/model/Bar.kt")
        realFile.parent.createDirectories()
        realFile.writeText("object Bar")

        root.resolve("feature").createDirectories()
        Files.createSymbolicLink(root.resolve("feature/payments"), root.resolve("submodules/shared/feature/payments"))

        val synced = SymlinkResolver.findSyncedPath(root, realFile)

        assertEquals(
            root.resolve("feature/payments/model/Bar.kt").toRealPath(),
            synced?.toRealPath(),
        )
    }

    @Test
    fun `returns null when no matching symlink exists`() {
        val root = tempProject()
        val realFile = root.resolve("submodules/shared/core/ui/src/commonMain/kotlin/Foo.kt")
        realFile.parent.createDirectories()
        realFile.writeText("object Foo")

        assertNull(SymlinkResolver.findSyncedPath(root, realFile))
    }

    @Test
    fun `returns null for a file already outside submodules`() {
        val root = tempProject()
        val realFile = root.resolve("core/ui/src/commonMain/kotlin/Foo.kt")
        realFile.parent.createDirectories()
        realFile.writeText("object Foo")

        assertNull(SymlinkResolver.findSyncedPath(root, realFile))
    }

    @Test
    fun `resolves when the submodules directory sits above the project root`() {
        val checkout = tempProject()
        val projectRoot = checkout.resolve("app")
        projectRoot.createDirectories()

        val realFile = checkout.resolve("submodules/shared/core/ui/src/commonMain/kotlin/Foo.kt")
        realFile.parent.createDirectories()
        realFile.writeText("object Foo")

        projectRoot.resolve("core").createDirectories()
        Files.createSymbolicLink(projectRoot.resolve("core/ui"), checkout.resolve("submodules/shared/core/ui"))

        val synced = SymlinkResolver.findSyncedPath(projectRoot, realFile)

        assertEquals(
            projectRoot.resolve("core/ui/src/commonMain/kotlin/Foo.kt").toRealPath(),
            synced?.toRealPath(),
        )
    }
}
