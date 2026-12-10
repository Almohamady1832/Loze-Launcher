# Loze Launcher

Loze Launcher runs Minecraft: Java Edition on Android. It is a fork of
[Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2): the same launcher underneath,
with its interface rebuilt around a different design, one focus per screen, larger type, and controls
sized for a phone held sideways.

**This is an unofficial modified version.** It is not made, endorsed, sponsored or supported by the
Zalith Launcher team, and problems with Loze should not be reported to them.

## Install

1. Open the [Releases](../../releases) page and download `LozeLauncher-0.1.2.apk`.
2. Open the file on your phone. Android asks once for permission to install apps from your browser or
   file manager; allow it for that app.
3. Start Loze, let it unpack the files it needs on first launch, then install a Minecraft version from
   the Download screen.

Every Loze release is signed with the same key, so a newer version installs straight over an older one
and keeps your instances.

**You need your own copy of Minecraft: Java Edition** and a Microsoft account that owns it. Loze is a
launcher: it downloads the game files with the account you sign in with. It does not include the game,
and it is not affiliated with Mojang or Microsoft.

## What is in this repository

- The full source of Loze Launcher 0.1.0: Zalith Launcher 2 at tag `2.9.2`, plus the Loze interface
  layer.
- `latest.json`, the small file the app's own update check reads. Publishing a new version means
  creating a release and pointing this file at it.

## Build it yourself

See [BUILDING.md](BUILDING.md). The build needs the Android SDK, the NDK and Rust. The APK is about
180 MB because it ships the Java runtimes and the native libraries Minecraft needs.

## Licence and credit

Loze Launcher is free software under the **GNU General Public License, version 3 or later**, the same
licence as the project it is forked from. The full licence text is in [LICENSE](LICENSE), and the
copyright notices in the source files are kept exactly as they were.

Zalith Launcher 2 states additional terms under section 7 of that licence, and Loze keeps them:

1. **A modified version must be distinguishable from the original.** It must not carry the name
   "ZalithLauncher" or the abbreviation "ZL", nor a name close enough to be confused with the official
   one, and it must say on its startup screen that it is an **Unofficial Modified Version**. Loze
   Launcher is named differently, keeps its own package name, and prints that line on its startup
   screen.
2. **Copyright notices stay.** None of the notices the program displays may be removed.
3. **The upstream User Agreement and Privacy Policy are not covered by the GPL.** They belong to the
   official builds only. A modified version must not bundle, copy or imitate them, and a build without
   them skips the agreement screen at startup. Loze does not include them.

It also stands on a great deal of other people's work:

- **Zalith Launcher 2**, Copyright (C) 2025-2026 MovTery and contributors, the project this is forked
  from.
- **Fold Craft Launcher (FCL)**, **HMCL**, **PCL2** and **PojavLauncher**, whose code and assets the
  launcher builds on.
- The **BMCL API** mirror, **Modrinth**, **MCMOD** and the Weblate translators.
- **Mesa**, **GL4ES**, **LWJGL**, **SDL**, **OpenAL** and the Java runtimes it ships.
- **Space Grotesk** and **JetBrains Mono**, both under the SIL Open Font License 1.1.

The launcher is distributed without warranty, as the licence says.
