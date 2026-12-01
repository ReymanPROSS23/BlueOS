# Installing BlueOS 1.0 on Redmi Note 12 4G NFC (`topaz`)

This fork is built for one device only: **Redmi Note 12 4G NFC** (`topaz`, SM6225 / Khaje).

1. Unlock the bootloader (if not already unlocked).
2. Flash the matching firmware (HyperOS 2.x for `topaz`).
3. The build is a standard LineageOS OTA zip:
   - `adb sideload BlueOS-1.0-topaz-*.zip` from Lineage recovery, or
   - `fastboot flash -S 256M super super.img` with `boot`/`vendor_boot` from the same build.
4. Wipe data on the first install (or `fastboot erase frp` if the lock screen PIN cannot be set).
5. Reboot.

Device-specific notes, known issues and build instructions: [`ports/topaz/README.md`](ports/topaz/README.md).

Port by [ReymanPROSS23](https://github.com/ReymanPROSS23) ·
[Telegram](https://t.me/ReymanPROSS23).
