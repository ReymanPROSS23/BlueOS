# Redmi Note 12 4G NFC (`topaz`) — порт LineageOS 24.0 / BlueOS 1.0

Порт собран и проверен на реальном устройстве (23021RAA2Y, SM6225/Khaje).
База: device tree `xiaomi-topaz-dev` (ветка `lineage-23.2`), перенесённый на
LineageOS 24.0 (Android 17), плюс `vendor/blueos` 1.0.

## Что работает (проверено на устройстве)

| Узел | Статус |
|---|---|
| Загрузка, экран, тач | ✅ |
| Звук: динамик, микрофон, звонки, рингтон | ✅ |
| Голоса персонажей BlueOS (поток «Мультимедиа») | ✅ |
| Камера (7 устройств, 6 API1) | ✅ |
| Отпечаток (разблокировка) | ✅ |
| NFC + оплата (Mir Pay) | ✅ |
| LTE, SIM, Wi-Fi | ✅ |
| Вибрация (one-shot) | ⚠️ только простые эффекты |
| Bluetooth (A2DP) | ❌ нет BT-прошивки в блобах |
| AOD/локскрин | ✅ (AOD включён по умолчанию) |

## Что нужно подготовить

1. LineageOS 24.0 source tree + `manifests/topaz-local.xml`.
2. `vendor/blueos` (тег `v1.0`) — **без** `media/` (ассеты персонажей не
   публикуются) и без ключей подписи.
3. Положить проприетарные файлы из своего стокового ROM (в репозиторий они не
   входят):
   - `aw87xxx_acf.bin` → `device/xiaomi/topaz/configs/firmware/`;
   - (при необходимости) BT-прошивка → `/vendor/firmware/`.
4. Прогнать `scripts/apply-all-fixes.sh` (см. `PORT-FIXES.md`) и
   `scripts/apply-device-fixes.sh`.
5. Собрать: `breakfast topaz && m bacon`.

## Ключевые отличия от «просто LOS 24.0»

- display HAL — `hardware/qcom-caf/sm6225/display` (ядро без ION, только
  DMABUF heaps), `vendor.gralloc.use_dma_buf_heaps=1`;
- power HAL — SELinux-метка `hal_power_default_exec`;
- аудио — весь стек 23.2 собран из исходников, фикс `usecaseIdLUT`,
  `AUDIO_FEATURE_ENABLED_EC_REF_CAPTURE`, микшер из crDroid 11.2 + `aw87xxx_acf.bin`;
- отпечаток — пустой keylayout для `uinput-goodix`;
- FRP: перед первой настройкой пароля нужен `fastboot erase frp`
  (иначе `Cannot change credential while factory reset protection is active`);
- прошивка: `fastboot flash -S 256M super flash/super.img`.

## Ограничения

- Ассеты персонажей (Nexon/Yostar) в публичную сборку не входят.
- Ключи подписи не публикуются (сборка — с test-keys).
- Bluetooth A2DP требует BT-прошивки из полного стокового ROM.

## Благодарности

- **Автор BlueOS** — **GDmio** ([m89wppy](https://github.com/m89wppy)): сама прошивка,
  интерфейс, персонажи и разрешение на порт.
- **Команда и поддержка BlueOS** (из `thanks.json`):
  - `@Bzdyak` — донатер, активный участник группы;
  - `@lsd4me` — админ, помощник, тестер, донатер;
  - `@Vakinge`, `@userdomkpat`, `@Jklomlsf` — донатеры;
  - `@imperklyde`, `@phantom1ch` — админы, помощники, тестеры;
  - `@neon_bit` — друг проекта;
  - Claude — «просто лучший».
- **Порт на Redmi Note 12 4G NFC (`topaz`)** — **ReymanPROSS23**
  ([GitHub](https://github.com/ReymanPROSS23) · [Telegram @ReymanPROSS23](https://t.me/ReymanPROSS23)):
  device tree, display/audio/power HAL, отладка на реальном устройстве.
- **Основа порта** — LineageOS 24.0, device tree
  [xiaomi-topaz-dev](https://github.com/xiaomi-topaz-dev), crDroid 11.2
  (сверка и аудио-конфиги).
