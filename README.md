# Cat Surprise

A Fabric mod for Minecraft **1.21.11**.

On launch it:

- Opens a desktop window with the cat image and **rawrrrr**
- Plays the Rawr Krakatau meme sound
- Writes `ohhhhhhhhh.txt` to your Desktop (Downloads if Desktop is not writable)
- Opens the default browser to search **hello man!**
- Crashes Minecraft before the game opens with a long **Ohhhh ce..faci😈 / rawrrrr / ohhhhhhhhh** message

Closing the cat window with X brings it back. Ending the `javaw` process in Task Manager brings back **10** windows. Doing that again brings back 10 again. Stop it by ending **all** `javaw` tasks (the window process and the watcher). There is no Windows startup persistence.

## Requirements

- Windows 10 or Windows 11
- Minecraft 1.21.11
- [Fabric Loader](https://fabricmc.net/use/) for 1.21.11
- Java 21 JDK at:

  `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`

Java 8 is not supported. `build.bat` points Gradle at that JDK for the build only. It does not change global Windows environment variables.

## Download

https://github.com/vladgaming166-prog/cat-surprize/raw/cursor/cat-surprise-mod-a1f4/dist/cat-surprise-1.0.3.jar

Copy that file into `%appdata%\.minecraft\mods` and delete older `cat-surprise-*.jar` files. Fabric API is not required.

## Build

```bash
./gradlew build
```

Or run `build.bat` on Windows. The remapped JAR is `build/libs/cat-surprise-1.0.3.jar`.

## License

MIT
