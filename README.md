# BlueOS

**English** | [Русский](README.ru.md)

BlueOS is a fan-made Android ROM inspired by **Blue Archive**, based on **LineageOS 24.0 (Android 17)**.
It is developed on the **Google Pixel 6a**; this fork ports it to the **Redmi Note 12 4G NFC** (`topaz`).

## Download BlueOS

| Device | Build | Instructions |
| --- | --- | --- |
| **Redmi Note 12 4G NFC** (`topaz`) | 1.0 · community port (release / debug) | [Install](INSTALL.md) |

This fork is maintained for a single device — Redmi Note 12 4G NFC (`topaz`).
Build instructions and device notes: [`ports/topaz/README.md`](ports/topaz/README.md).

## What's new in 1.0

- BlueOS settings hub and settings backup and restore.
- Resizable home screen folders and app multi-select.
- Updated lock screen preview and volume controls.
- Character conversation and an offline wake phrase for Russian speech.

## Screenshots

<table>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/home-chibi.jpg" alt="3D chibi and widgets"><br><sub>3D chibi and widgets</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/lobby.jpg" alt="Lock-screen lobby"><br><sub>Lock-screen lobby</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/lock-moe.jpg" alt="Moe clock"><br><sub>Moe clock</sub></td>
</tr>
</table>

<sub>Captured on a Pixel 6a. Characters, scenes and custom wallpapers were added separately.</sub>

## Character files

Blue Archive models, voices, music and other game files are excluded from the source and builds. Import your own files on the phone through **Wallpaper & style → Character → Add character files**. [Import guide](ASSETS.md)

Find updates and files for import in the [BlueOS Telegram channel](https://t.me/BlueOSfirmware).
BlueOS is an unofficial fan project and is unaffiliated with Nexon, Yostar or NEXON Games.

## Source and documentation

- [BlueOS 1.0 source](https://github.com/m89wppy/BlueOS/tree/v1.0)
- [Build BlueOS](BUILDING.md) and [port it to another device](PORTING.md)
- [Guide for AI coding agents](AGENTS.md)
- [Acknowledgements](THANKS.md)

## What's inside
- `config/blueos.mk` — everything that hooks BlueOS into the build (one line in `vendor/extra/product.mk`).
- `patches/<project>/*.patch` — changes to LineageOS/AOSP code: SystemUI, the launcher, Wallpaper & style,
  Settings, Clock, Calendar, Gallery, recovery. They apply by themselves on `source build/envsetup.sh`.
- `libs/arona` — the shared library: BlueOS settings, colour roles, phone motion, weather, characters.
- `overlay/` — resources over the stock ones (names, default values).
- `fonts/`, `media/` (logo, boot animations), `sepolicy/`.
- `tools/` — the scripts that made the logo, the animations, the fonts and the Moe clocks.

## Licences
- **If you take something from BlueOS, credit the author.** BlueOS' own code and media are © 2026 m89wppy: the
  patches, `libs`, `tools`, `config`, `overlay`, the logo, the boot animations and its own sounds. They are under the
  Apache License 2.0 with one added condition ([LICENSE](LICENSE)).
  - The condition applies when you distribute BlueOS or work based on it: a ROM, GSI, port or fork, or code, patches
    or media from here.
  - Keep the [NOTICE](NOTICE) file.
  - Say in your project's description, release notes or README that it is based on BlueOS by m89wppy, with a link to
    https://github.com/m89wppy/BlueOS .
  - Distribution without that is not licensed, and the author may ask for it to be taken down.
  - Installing and using BlueOS on your own phone needs nothing at all.
- The LineageOS/AOSP code that the patches change keeps its own licence (Apache License 2.0).
- The fonts in `fonts/` are under the SIL Open Font License (`OFL.txt` files next to them).
- The Moe clock digits come from [Moe-Counter](https://github.com/journey-ad/Moe-Counter), MIT
  (`media/moe/src/LICENSE-Moe-Counter`).
- `prebuilts/spine` — [Spine Runtimes](https://esotericsoftware.com/spine-runtimes-license) by Esoteric Software.
  Under their licence everyone who uses the Spine runtime needs their own Spine Editor licence. More in
  [NOTICE.md](NOTICE.md).
