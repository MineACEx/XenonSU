# Загрузка

<div class="download-grid">

<div class="download-card">

## Последний релиз

APK менеджера. Схема версий — `vMAJOR.MINOR.PATCH`, код версии —
`major * 10000 + minor * 100 + patch`, поэтому `v1.0.0` — это `10000`.

<div class="pill-row">
<a class="pill VPButton brand" href="https://github.com/MineACEx/XenonSU/releases/latest">Скачать последний APK</a>
<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU/releases">Все релизы</a>
</div>

</div>

<div class="download-card">

## Что нужно

| | |
| :--- | :--- |
| Android | 13+ для менеджера, 12+ для ядра |
| Архитектура | arm64-v8a |
| Ядро | GKI `android12-5.10` … `android17-6.18` |
| Разблокированный загрузчик | обязателен |

</div>

</div>

## Перед прошивкой

Сделайте резервную копию `boot` и `init_boot` текущего слота. Загружающийся пропатченный образ —
не замена плану восстановления.

```bash
adb shell "su -c 'dd if=/dev/block/by-name/init_boot$(getprop ro.boot.slot_suffix) of=/sdcard/init_boot.img'"
adb pull /sdcard/init_boot.img
```

## Какой файл?

Менеджер поставляется одним APK. Модули ядра лежат внутри него — больше ничего скачивать не нужно,
и отдельной сборки ядра, которую надо подбирать, тоже нет.

## Проверка загрузки

Каждый релиз несёт файл `SHA256SUMS`:

```bash
sha256sum -c SHA256SUMS
```
