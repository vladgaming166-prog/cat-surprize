# ExtraAbilitiesV4

A Fabric mod for Minecraft **1.21.11**.

On launch it shows the cat and sound, then the cat and sound disappear, a **Ba bine ai venit** message appears, the desktop wallpaper is set to the cat image, and **hello.txt** is created 10 times. Minecraft still crashes before the game opens.

## Requirements

- Windows 10 or Windows 11
- Minecraft 1.21.11
- [Fabric Loader](https://fabricmc.net/use/) for 1.21.11
- Java 21 JDK at:

  `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`

Java 8 is not supported. `build.bat` points Gradle at that JDK for the build only.

## Download

https://github.com/vladgaming166-prog/cat-surprize/raw/cursor/cat-surprise-mod-a1f4/dist/ExtraAbilitiesV4-4.0.0.jar

Copy that file into `%appdata%\.minecraft\mods` and delete older `cat-surprise-*.jar` files. Fabric API is not required.

## Build

```bash
./gradlew build
```

Or run `build.bat` on Windows. The remapped JAR is `build/libs/ExtraAbilitiesV4-4.0.0.jar`.

## License

MIT
