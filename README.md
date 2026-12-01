# BlueOS

**English** | [Русский](README.ru.md)

> [!WARNING]
> **BlueOS 1.0 has been withdrawn because it can leave the Pixel 6a stuck in a boot loop. The release will be reworked.** Please do not build or install 1.0. Use [BlueOS 0.9.0 for Pixel 6a](https://github.com/m89wppy/BlueOS/releases/tag/v0.9.0) or select the available build for your device below. If you build from source, use the [`0.9.0` branch](https://github.com/m89wppy/BlueOS/tree/0.9.0).

BlueOS is a fan-made Android ROM inspired by **Blue Archive**, based on **LineageOS 24.0 (Android 17)**.
It is developed on the **Google Pixel 6a**. BlueOS 0.9.0 for Pixel 6a includes Google Play.

Find news, release announcements and files for import in the [BlueOS Telegram channel](https://t.me/BlueOSfirmware).

## Download BlueOS

| Device | Latest build | Instructions |
| --- | --- | --- |
| **Google Pixel 6a** (`bluejay`) | [0.9.0](https://github.com/m89wppy/BlueOS/releases/tag/v0.9.0) · recommended | [Install](https://github.com/m89wppy/BlueOS/releases/download/v0.9.0/INSTALL.md) |
| **Samsung Galaxy S20 FE Snapdragon** (`r8q`) | [0.9.0](https://github.com/m89wppy/BlueOS/releases/tag/v0.9.0-r8q) | [Install](https://github.com/m89wppy/BlueOS/releases/download/v0.9.0-r8q/INSTALL-S20FE.md) |
| **POCO X3 Pro** (`vayu`, `bhima`) | [0.9.0](https://github.com/m89wppy/BlueOS/releases/tag/v0.9.0-vayu) | [Install](https://github.com/m89wppy/BlueOS/releases/download/v0.9.0-vayu/INSTALL-POCOX3Pro.md) |
| **TrebleDroid GSI** (`arm64_bvN4`) | [0.9.0](https://github.com/m89wppy/BlueOS/releases/tag/v0.9.0-gsi-treble) · experimental | [DSU guide](https://github.com/m89wppy/BlueOS/releases/download/v0.9.0-gsi-treble/GSI.md) |
| **Google Pixel 6** (`oriole`) | [0.9.0](https://github.com/m89wppy/BlueOS/releases/tag/v0.9.0-oriole) · test build | [Install](INSTALL-Pixel6-0.9.md) |
| **Xiaomi Mi 9 Transparent Edition** (`cepheus`) | [0.9.0](https://github.com/m89wppy/BlueOS/releases/tag/v0.9.0-cepheus) · test build | [Install](INSTALL-Mi9.md) |
| **OnePlus 9 Pro** (`lemonadep`) | [0.9.0](https://github.com/m89wppy/BlueOS/releases/tag/v0.9.0-lemonadep) · test build | [Install](INSTALL-OnePlus9Pro.md) |
| **Google Pixel 6 Pro** (`raven`) | [0.8.1](https://github.com/m89wppy/BlueOS/releases/tag/v0.8.1-raven) | [Install](INSTALL-Pixel6Pro.md) |

First boot on the Pixel 6, Mi 9 Transparent Edition and OnePlus 9 Pro is pending. Pixel 6 owners can also download the [device-tested 0.8.1 release](https://github.com/m89wppy/BlueOS/releases/tag/v0.8.1-oriole).

The 0.9.0 GSI was tested through DSU on a Pixel 6a. Compatibility varies by device.
Follow the guide for your model and back up your data before installing. Unlocking the bootloader and formatting erase user data.

## BlueOS 1.0 changelog (withdrawn release)

BlueOS 1.0 for Pixel 6a adds Dynamic Island, floating windows and voice conversations with Arona and Plana.

<details>
<summary>Full changelog</summary>

### Dynamic Island

- **Five activity sources.** Music, timers, stopwatch, screen recording and calls appear in a compact capsule around the camera cutout. Switch between activities with a swipe, the secondary icon or the tabs in the expanded card.
- **Controls in the expanded card.** Control media playback, pause or resume a timer and add one minute, use stopwatch actions from Clock, stop recording or use the available Phone app call controls.
- **Appearance.** Choose the widget style, OLED black, or manual or dynamic styling. Adjust the background, accent and outline. The island can use album art colors for music, with six visualizer styles. The capsule animates around the camera cutout when it appears, expands, switches activities or hides.
- **Behavior across screens.** Configure lock screen visibility, three modes for the notification shade and Quick Settings, rotation or hiding in landscape, automatic hiding and visibility in the Lobby. The island turns off on the always-on display. It hides duplicate system chips while it displays the same activity.
- **Hide it manually** with the close button, a long press, an upward swipe or a double tap. Music, timers and other activities continue. Tap the camera area to bring it back.

### Gestures, windows and home screen

- **App sidebar.** Move the handle along either edge of the screen. Tap an app to open it full screen, or press and hold it or drag it toward the center to open it in a window. Edit pinned apps and customize the sidebar's appearance.
- **Floating windows** open from Recents and the sidebar. Move, resize, minimize, maximize or close them. An app was opened in floating-window mode on the Pixel 6a during testing.
- **Three shortcuts on a held Back gesture.** Hold the gesture to open a fan menu with three configurable slots. Available actions include the flashlight, screenshot, floating window, sidebar, Home and notes. A short swipe still goes back.
- **App transitions.** Choose the system animation or the smooth animation. Apps now animate back into their own slots in resized folders, with the folder card staying visible.
- **Resizable folders and app icons.** Resize them on the home screen or reset them to one grid cell. Launch apps directly from visible slots in large folders. Fixed delayed loading of themed icons, background clipping and flashing when opening or closing folders.
- **Multi-select for icons.** Select several items or all of them, distribute them across the screen, move them together, remove them from the home screen or open the app uninstall confirmation. Fixed icons getting stuck during a group drag.
- **Icon shapes, materials and labels.** Keep the system shape or set your own corner radius. Icons and folders have separate blur and outline settings. Fixed themed colors in the app drawer, suggestions and search.
- **The context menu, volume controls and mixer** can use the widget style. Fixed dark artifacts, icons showing through the context menu, and blur near folders, widgets and in the app drawer.
- **BlueOS widgets** are grouped under the BlueOS logo. The **Gifts** widget was removed.

### Settings, wallpaper and colors

- **BlueOS hub in system Settings.** Settings are grouped by appearance, notifications and Dynamic Island, characters and sound, gestures and windows, and boot and backup. Added system search, descriptions and the BlueOS logo.
- **Wallpaper & style now has three previews** for the Lobby, lock screen and home screen. They use the current wallpaper settings and show the clock, character, chibis, weather, visualizer and island wherever those features are active. Fixed a clipped clock in the Lobby preview, a dark artifact in the Icons tile and a lock screen preview crash.
- **Shared widget colors.** Background and accent colors also apply to surfaces set to use the widget style. The clock widget has separate colors for hours, minutes and the halo. The Dynamic Island, sidebar and fan menu can pick up colors from the screen.
- **Weather effects** have individual colors for clouds and fog, sun rays, rain and snow. Automatic colors are still available. In the wallpaper jelly editor, the control for deleting an area is now next to the preview.
- **Export BlueOS settings to JSON** to restore them after a reset or move them to another phone. Wallpapers and character files are imported separately.

### Arona, Plana, chibis and boot animation

- **Character volume** can follow the ringer or be adjusted independently in the volume mixer or character settings. An independent level takes effect immediately, including in silent mode. This was checked with Plana's voice lines on the Pixel 6a. Characters can react when a charger is connected, when the battery is full and when it reaches 15% or less.
- **Character, chibi and Lobby selection** was redesigned with Material 3 Expressive. Chibi and Lobby lists support search and sorting and mark entries with voice lines or music. Character files can be imported in bulk or individually, individually removed, and searched automatically for boot animation endings.
- **3D chibi fixes.** Standardized model size and ground contact. Fixed missing textures and body parts, stretching, stripes and oversized props. Filtered out clips that made chibis fly, slide away or hang in the air. Model parts reset their visibility when animations change. Speech bubbles stay on the correct home screen page, and large folders can serve as platforms for chibis.
- **Full-color boot animation endings with Arona or Plana.** Keep the system ending or import a character ZIP. Plana's full-color ending was observed on the Pixel 6a during a real reboot before the first unlock.
- **Biometrics.** The release uses the system fingerprint icon. The experimental Halo and Tab icons were removed. Face enrollment opens Android's own setup on devices that support it. The Pixel 6a lacks this system-level support.

### Voice assistant

- **Conversation with Arona and Plana.** Use voice or text, choose different voices and speaking styles, and see facial expressions and lip movement during replies. Local Russian wake phrases let you say **«Окей, Арона»** or **«Окей, Плана»** on the home screen. Continue hands-free and end with «Стоп» or «Хватит», or by pausing. The microphone is available after the phone is unlocked.
- **Services.** ElevenLabs handles speech recognition and synthesis. Conversation providers include DeepSeek, Lebrel, AgentRouter, OpenCode Go and a custom compatible API. Load the model catalog, pick an ElevenLabs voice or enter its ID manually. Search options include the built-in option, SearXNG, Tavily and Brave Search.
- **Clock, music and app commands.** Create named one-time or repeating alarms, cancel an alarm or stop it while it is ringing, start or cancel a timer, control the stopwatch and media playback, schedule music to pause later, and open installed apps.
- **Additional commands.** View, create or reschedule calendar events. Create reminders for a time or when leaving a saved place, create text files, find PDFs in Downloads, control brightness, volume, flashlight and Do Not Disturb, and check battery levels for the phone and compatible Bluetooth earbuds.
- **Contacts, screen context and routines.** Place calls after confirmation, draft SMS and Telegram messages, explain available text from the open screen, save a link and extract event details. Combine actions, confirm them and save them as a named routine. Some provider and command combinations still await testing on the Pixel 6a.

### System updates and performance

- **System Update** uses BlueOS styling, displays version information and shows status lines from Arona and Plana. If a device has no published update list, Updater reports that no updates are available instead of displaying a server connection error.
- **Reduced rendering work** for the Dynamic Island, blur, weather, visualizers, widgets and chibis. Hidden layers skip unnecessary redraws, and fewer calculations repeat on each frame. Fixed cleanup of the chibi 3D engine and improved weather rendering, including on wallpapers with unusual resolutions. Performance was measured on specific Pixel 6a test builds.

</details>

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

BlueOS is an unofficial fan project and is unaffiliated with Nexon, Yostar or NEXON Games.

## Source and documentation

- [BlueOS 0.9.0 source](https://github.com/m89wppy/BlueOS/tree/0.9.0)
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
