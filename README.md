# Cat Surprise

A Fabric mod for Minecraft **1.21.11** that shows a cute cat whenever the game launches.

Window / overlay title: **YOU HAVE BEEN CAT-IFIED!**

The cat PNG is packed inside the mod JAR. Nothing extra has to be installed besides Fabric Loader and this mod.

Minecraft itself turns on Java headless mode, which would hide a normal Swing window. This mod:

1. Starts a separate `javaw` process so a real desktop window can appear.
2. Draws the cat on the Minecraft title screen (click to continue).
3. Tries an in-process Swing backup after forcing headless off.

## Requirements

- Windows 10 or Windows 11
- Minecraft 1.21.11
- [Fabric Loader](https://fabricmc.net/use/) for 1.21.11
- Java 21 JDK at:

  `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`

Java 8 is not supported. `build.bat` points Gradle at that JDK for the build only. It does not change global Windows environment variables.

## Download

Ready-to-install mod JAR (Minecraft 1.21.11, Fabric):

https://github.com/vladgaming166-prog/cat-surprize/raw/cursor/cat-surprise-mod-a1f4/dist/cat-surprise-1.0.1.jar

Copy that file into `%appdata%\.minecraft\mods` and **delete any older `cat-surprise-1.0.0.jar`**. Fabric API is not required.

## Build

1. Install the JDK at the path above.
2. Double-click `build.bat`, or run it from Command Prompt in this folder.
3. Wait until the script prints `BUILD SUCCESSFUL`.
4. Copy the remapped mod JAR from `build/libs/`. Use `cat-surprise-1.0.1.jar` (not `-sources` or `-dev`).

`build.bat` runs `gradlew.bat build` and leaves the finished JAR in `build/libs/`.

On Linux or macOS you can build with the same Gradle wrapper:

```bash
./gradlew build
```

## Install in Minecraft

1. Install Minecraft 1.21.11.
2. Install Fabric Loader for 1.21.11 (Fabric API is not required).
3. Copy `cat-surprise-1.0.1.jar` into your `mods` folder:

   `%appdata%\.minecraft\mods`

4. Remove older Cat Surprise jars from that folder.
5. Launch Minecraft with the Fabric 1.21.11 profile.

When the client starts you should see:

- A desktop window titled **YOU HAVE BEEN CAT-IFIED!** (it may appear behind Minecraft if the game is exclusive fullscreen — Alt+Tab to it).
- The same cat covering the Minecraft title screen until you click.

## Project layout

| Path | Purpose |
| --- | --- |
| `src/main/java/com/catsurprise/CatSurprisePreLaunch.java` | Spawns the desktop cat window before Minecraft goes headless |
| `src/main/java/com/catsurprise/CatSurpriseClient.java` | Client backup if the popup process did not start |
| `src/main/java/com/catsurprise/CatPopup.java` | Standalone javaw entrypoint for the OS window |
| `src/main/resources/fabric.mod.json` | Fabric mod metadata |
| `src/main/resources/assets/cat-surprise/textures/gui/cat.png` | Embedded cat image |
| `src/main/resources/assets/cat-surprise/icon.png` | Mod menu / JAR icon |
| `build.bat` | Windows build using the specified Java 21 JDK |
| `gradlew` / `gradlew.bat` | Gradle wrapper |

## License

MIT
