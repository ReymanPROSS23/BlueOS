# BlueOS

[English](README.md) | **Русский**

BlueOS — фанатская прошивка в стиле **Blue Archive** на базе **LineageOS 24.0 (Android 17)**.
Разрабатывается на **Google Pixel 6a**; этот форк — порт на **Redmi Note 12 4G NFC** (`topaz`).

## Скачать BlueOS

| Устройство | Сборка | Инструкция |
| --- | --- | --- |
| **Redmi Note 12 4G NFC** (`topaz`) | 1.0 · порт сообщества (release / debug) | [Установка](INSTALL.ru.md) |

Форк ведётся под одно устройство — Redmi Note 12 4G NFC (`topaz`).
Сборка и заметки по устройству: [`ports/topaz/README.md`](ports/topaz/README.md).

## Что нового в 1.0

- Раздел настроек BlueOS, резервное копирование и восстановление настроек.
- Изменение размера папок и выбор нескольких приложений на рабочем столе.
- Обновлённые предпросмотр экрана блокировки и управление громкостью.
- Разговор с персонажем и офлайн-распознавание русской фразы активации.

## Как это выглядит

<table>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/home-chibi.jpg" alt="3D-чиби и виджеты"><br><sub>3D-чиби и виджеты</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/lobby.jpg" alt="Лобби на экране блокировки"><br><sub>Лобби на экране блокировки</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/lock-moe.jpg" alt="Часы Moe"><br><sub>Часы Moe</sub></td>
</tr>
</table>

<sub>Снимки с Pixel 6a. Персонажи, сцены и пользовательские обои добавлены отдельно.</sub>

## Файлы персонажа

Модели, голоса, музыка и другие файлы Blue Archive в сборки и исходники не входят. Свои файлы можно добавить прямо на телефоне через **«Обои и стиль» → «Персонаж» → «Добавить файлы персонажа»**. [Инструкция по импорту](ASSETS.ru.md)

Обновления и материалы для импорта опубликованы в [Telegram-канале BlueOS](https://t.me/BlueOSfirmware).
BlueOS — неофициальный фанатский проект, который не связан с Nexon, Yostar или NEXON Games.

## Исходники и документация

- [Исходники BlueOS 1.0](https://github.com/m89wppy/BlueOS/tree/v1.0)
- [Сборка BlueOS](BUILDING.ru.md) и [портирование на другое устройство](PORTING.ru.md)
- [Руководство для ИИ-агента](AGENTS.md)
- [Благодарности](THANKS.ru.md)

## Что внутри
- `config/blueos.mk` — всё подключение BlueOS к сборке (одна строка в `vendor/extra/product.mk`).
- `patches/<проект>/*.patch` — изменения кода LineageOS/AOSP: SystemUI, лаунчер, «Обои и стиль», Настройки,
  Часы, Календарь, Галерея, recovery. Ставятся сами при `source build/envsetup.sh`.
- `libs/arona` — общая библиотека: настройки BlueOS, роли цветов, движение телефона, погода, персонажи.
- `overlay/` — ресурсы поверх стоковых (названия, значения по умолчанию).
- `fonts/`, `media/` (логотип, анимации загрузки), `sepolicy/`.
- `tools/` — скрипты, которыми сделаны логотип, анимации, шрифты и часы Moe.

## Лицензии
- **Если берёте что-то из BlueOS, укажите автора.** Код и материалы BlueOS — © 2026 m89wppy: патчи, `libs`, `tools`,
  `config`, `overlay`, логотип, анимации загрузки и свои звуки. Они распространяются под Apache License 2.0 с одним
  дополнительным условием ([LICENSE](LICENSE)).
  - Условие действует, когда вы распространяете BlueOS или работу на его основе: прошивку, GSI, порт, форк, код,
    патчи или материалы отсюда.
  - Сохраните файл [NOTICE](NOTICE).
  - Напишите в описании, примечаниях к релизу или README своего проекта, что он основан на BlueOS от m89wppy, со
    ссылкой на https://github.com/m89wppy/BlueOS .
  - Без этого распространение не разрешено, и автор может потребовать его удалить.
  - Ставить BlueOS на свой телефон и пользоваться им можно без всяких условий.
- Код LineageOS/AOSP, который меняют патчи, остаётся под своей лицензией (Apache License 2.0).
- Шрифты в `fonts/` — SIL Open Font License (файлы `OFL.txt` рядом).
- Цифры часов Moe — проект [Moe-Counter](https://github.com/journey-ad/Moe-Counter), MIT
  (`media/moe/src/LICENSE-Moe-Counter`).
- `prebuilts/spine` — [Spine Runtimes](https://esotericsoftware.com/spine-runtimes-license) (Esoteric Software).
  По их лицензии каждому, кто использует рантайм Spine, нужна своя лицензия Spine Editor. Подробнее в
  [NOTICE.md](NOTICE.md).
