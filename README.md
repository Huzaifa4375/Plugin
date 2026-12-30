# AIPlayer V4 — Foundation source package

**This ZIP contains source code, not a precompiled JAR.** It is Citizens-free and targets Paper 26.4.1 with Java 25.

## Implemented in this foundation

- `/aiplayer create <kingdom name> [1-12]` creates 1–12 persistent villager NPCs near the player and a small starter hall.
- `/aiplayer status` reports saved/loaded NPC counts.
- `/aiplayer remove` removes loaded NPCs marked by this plugin.
- NPC UUIDs are saved in `plugins/AIPlayer/config.yml`.
- No Citizens dependency.

## Not implemented yet

This is **not** the requested full autonomous civilisation simulator. It does not implement independent mining, gathering, crafting, farming, Nether portals/travel, ancient debris/netherite progression, villager trading or enchantment logic, kingdom diplomacy/wars/PvP, human-like player accounts, Hindi/English conversational AI, or universal TPA acceptance. Villagers use Minecraft's built-in villager behaviour only.

## Build with GitHub Actions

1. Create a GitHub repository named `AIPlayer-V4`.
2. Upload the **contents** of this project to the repository root. Include the hidden `.github` folder and its `workflows/build.yml` file.
3. Open the repository's **Actions** tab.
4. Select **Build AIPlayer V4** and choose **Run workflow** (or push to `main`/`master`).
5. When the workflow succeeds, open the run and download the `AIPlayer-V4-JAR` artifact.
6. Inside the artifact ZIP is `AIPlayer-4.0.0-foundation.jar`. Back up your world, put the JAR in `plugins/`, and restart the server.

## Build requirements

- JDK 25
- Gradle 9.1.0 or newer compatible with Java 25
- Internet access to resolve Paper API and its dependencies

Paper's documented repository, dependency coordinate, and Java 25 toolchain are used in `build.gradle`. The GitHub workflow compiles the source, but this package has not been run on your server. Check the server console after installation.
