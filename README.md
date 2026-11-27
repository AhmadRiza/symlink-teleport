# Symlink Teleport

An IntelliJ Platform plugin (Android Studio / IntelliJ IDEA) for projects that vendor a
git submodule and expose it to Gradle/the IDE through a tree of symlinks at the project
root (e.g. `core/ui` -> `submodules/shared/core/ui`).

In that setup, IDE features that resolve a file to its real path — the Git "Changes" view's
"Jump to Source", `git blame`, stack traces, etc. — land you on the submodule's real path,
which sits outside the content roots the IDE actually indexed. Autocomplete, "Find Usages",
and navigation don't work there.

Symlink Teleport adds two actions to jump between the two copies of a file:

- **Open Synced (Symlinked) Source** — from the real submodule path to the symlinked copy
  the IDE has indexed.
- **Open Actual (Real) Source** — the reverse: from the symlinked copy back to the real file
  (useful when you need to work with the submodule's own git history/tooling directly).

Both actions show up in the editor's context menu, the Project View context menu, and
(for "Open Synced Source") the Git Changes view and commit-message popup.

## Settings

`Settings | Tools | Symlink Teleport` lets you configure:

- **Submodules directory name** — the top-level directory your submodule(s) live under
  (default: `submodules`).
- **Extra search roots** — additional directories to search for the synced symlink, for
  projects where the symlinked copy lives outside the project root.

## Keyboard shortcuts

Neither action ships with a default keyboard shortcut, so it can't collide with your
existing keymap. Bind your own under `Settings | Keymap`, searching for "Symlink Teleport".

## Building

```bash
./gradlew buildPlugin
```

The built plugin zip is written to `build/distributions/`.

## License

[MIT](LICENSE)
