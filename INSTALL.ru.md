# Установка BlueOS 1.0 на Redmi Note 12 4G NFC (`topaz`)

Этот форк собран только под одно устройство: **Redmi Note 12 4G NFC** (`topaz`, SM6225 / Khaje).

1. Разблокируй загрузчик (если ещё не разблокирован).
2. Прошей подходящую прошивку (HyperOS 2.x для `topaz`).
3. Сборка — обычный LineageOS OTA zip:
   - `adb sideload BlueOS-1.0-topaz-*.zip` из Lineage recovery, либо
   - `fastboot flash -S 256M super super.img` + `boot`/`vendor_boot` из той же сборки.
4. При первой установке — вайп данных (или `fastboot erase frp`, если не ставится PIN).
5. Перезагрузись.

Заметки по устройству, известные проблемы и сборка: [`ports/topaz/README.md`](ports/topaz/README.md).

Порт: [ReymanPROSS23](https://github.com/ReymanPROSS23) ·
[Telegram](https://t.me/ReymanPROSS23).
