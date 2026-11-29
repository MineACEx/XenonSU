# Загрузка

<div class="download-grid">

<div class="download-card">

## Последний релиз

APK менеджера. Схема версий — `vMAJOR.MINOR.PATCH`, код версии —
`major * 10000 + minor * 100 + patch`, поэтому `v1.0.0` — это `10000`.

<div class="pill-row">
<a class="pill VPButton brand" href="https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">Скачать APK</a>
<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU/releases">Все релизы</a>
</div>

Ссылка ниже постоянная: она всегда указывает на последнюю версию и не меняется от релиза к релизу.

### Если GitHub медленный или недоступен

Это зеркала одного и того же файла. Используйте любое, которое открывается — прокси не нужен.

<div class="pill-row">
<a class="pill VPButton alt" href="https://gh.catmak.name/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">Зеркало 1</a>
<a class="pill VPButton alt" href="https://gh-proxy.com/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">Зеркало 2</a>
<a class="pill VPButton alt" href="https://ghfast.top/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">Зеркало 3</a>
</div>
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
