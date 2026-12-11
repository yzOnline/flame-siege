# Flame Siege

**A landscape castle-siege strategy game for Android. No internet, no ads, no in-app purchases — install and play.**

Every frame is drawn with plain Java and Android Canvas: no image packs, no game engine, no ad SDK, and the app does not request the network permission.

[![Release](https://img.shields.io/badge/release-1.7.1-E8B45A)](https://github.com/yzOnline/flame-siege/releases/latest)
[![Platform](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)](#install)
[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](#build)
[![License](https://img.shields.io/badge/license-MIT-3DA639)](#license)

**简体中文** | [English](README.en.md)

<p align="center">
  <img src="artwork/icon-512.png" width="132" alt="Flame Siege icon">
</p>

## Quick start

| I want to | Go to |
| --- | --- |
| Install the game | [Latest release](https://github.com/yzOnline/flame-siege/releases/latest) → download `FlameSiege-x.y.z.apk` |
| See older versions | [`releases/`](releases/) — every build from 1.0.0 to 1.7.1 is kept |
| Read the source | [`source/`](source/), importable into Android Studio |
| See what changed | [CHANGELOG.md](CHANGELOG.md) (Chinese) |

Requires Android 7.0+. Allow "install unknown apps" and you are done. The APK is signed with APK Signature Scheme v2 + v3, so updating over an older build keeps your save.

## What it is

- **One-screen siege**: your camp on the left, the enemy castle on the right. Drag a unit card into the green deployment zone to spawn it. Destroy the gate to win; lose your camp and you lose.
- **16 levels, 6 eras**: melee → gunpowder → mechanized → modern → futuristic → stellar. Unit looks and sky palette change with the era.
- **City building**: upgrade the city, reinforce walls, build arrow towers, construct houses for tax income, upgrade four unit classes in the armory, and appoint one of three generals.
- **Fully offline**: progress is stored locally in SharedPreferences. No account, no telemetry.

## How to play

- **Deploy**: press and hold a unit card, drag it into the green zone, release. Dropping outside the zone costs nothing.
- **Auto-targeting**: units pick the nearest enemy and chase it across the field; no micromanagement needed.
- **Four classes**: shield infantry hold the line, archers shoot from range, rams deal ~3.1× damage to the gate, catapults deal splash damage.
- **Tactics**: Fire burns the gate and nearby defenders; Drum gives +50% attack for 10s; each general has a 30s-cooldown skill (damage reduction + heal / rocket barrage / army charge).
- **Morale**: kills raise morale, up to +25% army attack; losing your own units lowers it.
- **Stars & speedrun**: 1–3 stars based on camp health, plus bonus gold for breaking the gate under par time.
- **Battle speed**: switch 1× / 2× at any time.

## Levels

| # | Level | Era | # | Level | Era |
| --- | --- | --- | --- | --- | --- |
| 1 | Gate Break | Melee | 9 | Iron Wall | Modern |
| 2 | Pass Seizure | Melee | 10 | Thunder Sea | Futuristic |
| 3 | City Fall | Melee | 11 | Sky Dome | Stellar |
| 4 | Gunpowder | Gunpowder | 12 | Star Gate | Stellar |
| 5 | Iron Tide | Gunpowder | 13 | Meteor | Stellar |
| 6 | Steel Armor | Mechanized | 14 | Molten Core | Stellar |
| 7 | Thunder | Modern | 15 | Void | Stellar |
| 8 | Endgame | Futuristic | 16 | Finale | Stellar |

Level names in the game are Chinese; this table is a translation for reference.

## Version history

Every APK and source archive stays in `releases/<version>/`; new releases never overwrite old ones.

| Version | APK | Source | Highlights |
| --- | --- | --- | --- |
| 1.7.1 | [APK](releases/1.7.1/FlameSiege-1.7.1.apk) | [Source](releases/1.7.1/FlameSiege-1.7.1-source.zip) | Fixed dead taps on level cards and the Deploy button. |
| 1.7.0 | [APK](releases/1.7.0/FlameSiege-1.7.0.apk) | [Source](releases/1.7.0/FlameSiege-1.7.0-source.zip) | 16 levels, morale, speedrun bonus, era sky palettes. |
| 1.6.0 | [APK](releases/1.6.0/FlameSiege-1.6.0.apk) | [Source](releases/1.6.0/FlameSiege-1.6.0-source.zip) | Battlefield art overhaul, general skills, 2× speed. |
| 1.5.1 | [APK](releases/1.5.1/FlameSiege-1.5.1.apk) | [Source](releases/1.5.1/FlameSiege-1.5.1-source.zip) | Removed lane markers; upgrades moved into a side panel. |
| 1.5.0 | [APK](releases/1.5.0/FlameSiege-1.5.0.apk) | [Source](releases/1.5.0/FlameSiege-1.5.0-source.zip) | 12 levels, stellar era, generals, walls and towers. |
| 1.4.0 | [APK](releases/1.4.0/FlameSiege-1.4.0.apk) | [Source](releases/1.4.0/FlameSiege-1.4.0-source.zip) | Separate city screen and a new icon. |
| 1.3.0 | [APK](releases/1.3.0/FlameSiege-1.3.0.apk) | [Source](releases/1.3.0/FlameSiege-1.3.0-source.zip) | Auto-targeting, cross-lane chasing, drag-to-deploy. |
| 1.2.0 | [APK](releases/1.2.0/FlameSiege-1.2.0.apk) | [Source](releases/1.2.0/FlameSiege-1.2.0-source.zip) | 8 levels, city economy, armory. |
| 1.1.0 | [APK](releases/1.1.0/FlameSiege-1.1.0.apk) | [Source](releases/1.1.0/FlameSiege-1.1.0-source.zip) | Portrait → landscape, camp left / castle right. |
| 1.0.0 | [APK](releases/1.0.0/FlameSiege-1.0.0.apk) | [Source](releases/1.0.0/FlameSiege-1.0.0-source.zip) | First portrait build: three lanes, four unit types. |

## Build

JDK 17, Android SDK (compileSdk 33, build-tools 37.0.0) and Gradle 8.x:

```bash
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk-17
gradle assembleRelease
```

`source/` and the archived source zips have the keystore and signing passwords removed, so a plain build produces an unsigned APK — configure your own signing.

## Tech notes

- Package `com.nebula.siege`; `minSdk 24`, `targetSdk 33`, `compileSdk 33`; landscape `sensorLandscape`.
- Plain Java + Android Canvas. No engine, no ads, no network permission, no device-data collection.
- Single Activity with one custom-drawn View; UI, icons and particles are all drawn in code.

## Known limitations

- Built and verified on a Linux cloud host without an Android device or emulator, so only compilation, manifest/asset checks and signature verification were done. Touch feel, layout on unusual screen sizes and frame rate at 2× still need a real device.
- In-game text is Simplified Chinese only.
- Saves are local; uninstalling clears progress.

## Feedback

Open an [issue](https://github.com/yzOnline/flame-siege/issues) with your device model, Android version, level number and reproduction steps. English is fine.

## License

MIT. Use, modify, redistribute and sell freely; keep the copyright notice and license text. See [LICENSE](LICENSE).
