<div align="center">

<img src="site/public/logo.svg" width="110" alt="XenonSU" />

# XenonSU

**Root-решение на базе KernelSU с нативным менеджером ColorOS 17 (COUI) и LKM-скрытием ядра.**

[![Release](https://img.shields.io/github/v/release/MineACEx/XenonSU?style=flat-square&color=4FC3F7)](https://github.com/MineACEx/XenonSU/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-13%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#требования)
[![Kernel](https://img.shields.io/badge/KMI-5.10%20%E2%80%93%206.18-8E8E93?style=flat-square)](#требования)
[![UAPI](https://img.shields.io/badge/UAPI-1%20%C2%B7%20v1.2.0-007AFF?style=flat-square)](#требования)

[English](README.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md) · **Русский**

[Документация](https://xenonsu.cn/ru/docs) · [Скачать](https://xenonsu.cn/ru/download)

</div>

---

## О проекте

**XenonSU** объединяет расширенный LKM-модуль ядра KernelSU и Android-менеджер, полностью переписанный на [COUI](https://github.com/suqi8/coui) — реализации дизайн-системы ColorOS 17 для Compose Multiplatform.

Созданный для современных GKI-устройств (`android12-5.10` – `android17-6.18`), XenonSU синхронизирует модуль ядра, демон `ksud` и менеджер по единому контракту (**`v1.2.0` / `10200` · `UAPI-1`**) и включает все восемь предсобранных `arm64-v8a` LKM-модулей в одном Release APK.

## Ключевые возможности

<table>
<tr><td width="50%" valign="top">

### Xenon Stealth v2 (Скрытие на уровне ядра)
Построен исключительно на публичных syscall-хуках и lock-free RCU — без приватных смещений структур, полная совместимость с Linux 5.10–6.18:
- **Скрытие путей и пакета менеджера**: возвращает `-ENOENT` при проверке следов Root, пользовательских путей и пакета менеджера для выбранных UID.
- **Тень `/dev/__properties__` для каждого приложения**: подменяет чувствительные свойства (`verifiedbootstate`, `flash.locked`, `adbd` и др.) только для выбранных приложений, **не отключая ADB на устройстве**.
- **Подмена ФС и блокировка сокетов**: подменяет OverlayFS/TmpFS в `statfs` на `EROFS` и блокирует абстрактные `AF_UNIX`-сокеты (`@magisk`, `@ksu`, `@zygisk`, `@frida` и др.).
- **Подмена `uname -r` и Радар зондов**: подмена версии ядра для отдельных приложений и кольцевой буфер на 64 события в реальном времени.

</td><td width="50%" valign="top">

### Bento-главная и Студия карточек
Модульный настраиваемый главный экран:
- **Свободная сетка Bento**: перетаскивание и изменение размера карточек (`1×1`, `2×1`, `1×2`, `2×2`) с пружинной физикой и скруглениями G2.
- **Студия пользовательских карточек**: 4 сохраняемых слота с предпросмотром в реальном времени, 4 стиля, 4 макета, 12 иконок и действия (выполнение Root Shell-команд с выводом или переход к встроенным экранам).
- **Свой фон Hero-карточки**: загрузка фото с адаптивным кадрированием и регулировкой затемнения.

</td></tr>
<tr><td width="50%" valign="top">

### Дизайн ColorOS 17 (COUI)
Нативная плавность на каждом экране:
- **Геометрия G2 и пружинная анимация**: непрерывная кривизна углов, необрезанные тени нажатия и единые отступы `24dp` в диалогах.
- **Живое стекло и темы**: Светлая, Тёмная, AMOLED и Monet-палитра; прозрачность и размытие нижней панели синхронизированы с выпадающими меню.
- **Пять языков**: Русский, English, 简体中文, 繁體中文 и 日本語.

</td><td width="50%" valign="top">

### AI-лаборатория
Потоковый анализ и аудит модулей:
- **Поиск конфликтов**: выявляет пересекающиеся хуки и риски циклической перезагрузки.
- **Разбор модулей**: объясняет изменения, вносимые модулем, простым языком.
- **Read-only аудит ZIP**: статическая проверка архивов до установки со сворачиваемым ходом рассуждений и точечным индикатором Брайля.

</td></tr>
</table>

## Скриншоты

<div align="center">
  <video src="https://github.com/MineACEx/XenonSU/raw/main/docs/media/XenonSU_Promo_1080p30.mp4" controls width="100%"></video>
  <p><sub><a href="docs/media/XenonSU_Promo_1080p30.mp4">Смотреть / скачать промо-видео 1080p</a></sub></p>
</div>

<p align="center">
  <img src="docs/screenshots/01-home-v120.jpg" width="30%" alt="Главная" />
  &nbsp;
  <img src="docs/screenshots/02-home-edit.jpg" width="30%" alt="Режим редактирования" />
  &nbsp;
  <img src="docs/screenshots/03-custom-card.jpg" width="30%" alt="Студия карточек" />
</p>
<p align="center">
  <img src="docs/screenshots/04-stealth.jpg" width="30%" alt="Xenon Stealth" />
  &nbsp;
  <img src="docs/screenshots/05-ai-lab.jpg" width="30%" alt="AI-лаборатория" />
</p>

## Требования

| Компонент | Требование |
| :--- | :--- |
| **Android** | Android 13+ для менеджера, Android 12+ для модуля ядра |
| **Архитектура** | `arm64-v8a` (`aarch64`) |
| **Ядро (GKI)** | `android12-5.10` – `android17-6.18` |
| **Контракт версий** | Единая версия менеджера, `ksud` и `kernelsu.ko` (`v1.2.0-10200` · `UAPI-1`) |
| **Загрузчик** | Разблокированный загрузчик для прошивки пропатченного `init_boot` / `boot` |

## Установка

1. Скачайте актуальный Release APK в разделе [GitHub Releases](https://github.com/MineACEx/XenonSU/releases).
2. Сохраните резервные копии стоковых образов `init_boot` и `boot`.
3. Откройте **XenonSU** → **Установить** → **Выбрать и пропатчить файл** и укажите стоковый образ.
4. Прошейте полученный образ через `fastboot` и перезагрузите устройство.

Подробности и восстановление описаны в [Руководстве по установке](https://xenonsu.cn/ru/docs/guide/installation).

## Руководство пользователя

1. **Xenon Stealth v2**: перейдите в **Настройки → Скрытие ядра**, включите главный переключатель, выберите приложения в списке **Защищённые приложения** и активируйте нужные модули (скрытие путей/менеджера, тень `/dev/__properties__` без отключения ADB, подмена `statfs`, блокировка абстрактных сокетов, подмена `uname -r`). Кнопка обновления в правом верхнем углу обновляет журнал **Радара зондов**.
2. **Bento-главная и Студия карточек**: нажмите иконку редактирования в шапке главного экрана, чтобы перетаскивать карточки или менять их размер (`1×1 / 2×1 / 1×2 / 2×2`). Нажмите **+**, чтобы открыть **Студию карточек** и создать карточки для запуска Root Shell-команд или быстрого перехода к разделам.
3. **Темы и фон Hero-карточки**: в разделе **Настройки → Внешний вид** можно выбрать фото для Hero-карточки и настроить затемнение; ползунки прозрачности и размытия нижней панели также синхронизируются с выпадающими меню.
4. **AI-лаборатория**: запускайте проверку конфликтов модулей, их разбор или read-only аудит ZIP-архивов до прошивки.

## Сборка из исходников

```bash
# 1. Поместите 8 собранных aarch64 *_kernelsu.ko в userspace/ksud/bin/aarch64/
# 2. Соберите ksud с именем пакета XenonSU и встройте в менеджер
KSU_PACKAGE_NAME=com.spectrum.xenon \
  cargo ndk -t arm64-v8a --platform 28 build --release --manifest-path userspace/ksud/Cargo.toml
cp target/aarch64-linux-android/release/ksud manager/app/src/main/jniLibs/arm64-v8a/libksud.so

# 3. Соберите Release APK
cd manager
./gradlew :app:assembleRelease
```

Готовый APK появится в `manager/app/build/outputs/apk/release/`.

**Важные нюансы сборки** (подробнее в [Руководстве по сборке](https://xenonsu.cn/ru/docs/guide/build)):
- **Встроенные `.ko`**: `userspace/ksud/bin/.gitignore` игнорирует `**/*.ko`. Скопируйте все 8 файлов `.ko` **до** сборки `ksud`. Проверка: `ksud kernel supported-kmi`.
- **Совпадение подписи**: V2-сертификат APK (`KSU_EXPECTED_SIZE` и `KSU_EXPECTED_HASH`) должен совпадать с параметрами, вшитыми в `kernelsu.ko` (`kernel/Kbuild` и `.github/workflows/build-lkm.yml`).
- **Сохранение данных в `libksud.so`**: не удаляйте `packaging { jniLibs { keepDebugSymbols += "**/libksud.so" } }`.

## Структура репозитория

```text
kernel/      Модуль ядра XenonSU (ядро KernelSU + Xenon Stealth v2)
uapi/        Общие заголовки UAPI ядра и userspace (KERNEL_SU_UAPI_VERSION = 1)
userspace/   Демон ksud (Rust) со встроенными LKM-модулями 5.10–6.18
manager/     Android-менеджер (Kotlin + Jetpack Compose + COUI)
site/        Сайт документации (VitePress, 5 языков)
```

## Участие в разработке

Приветствуются переводы, отчёты о совместимости модулей и улучшения документации. Перед изменением `kernel/`, `uapi/` или `userspace/ksud` ознакомьтесь с [AGENTS.md](AGENTS.md).

## Лицензия

Распространяется по лицензии **GPL-3.0**, как и [KernelSU](https://github.com/tiann/KernelSU). Подробнее см. [LICENSE](LICENSE).

## Апстрим и благодарности

- **[KernelSU](https://github.com/tiann/KernelSU)** — официальный апстрим, обеспечивающий базовую архитектуру root на уровне ядра, загрузчик LKM, протокол `supercall` и основу `ksud`.
- **[KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next)** — апстрим-форк и ориентир по совместимости GKI и развитию экосистемы.
- **[SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova)** — форк сообщества (преемник SukiSU-Ultra), послуживший ориентиром для компоновки менеджера, взаимодействий и дизайна функций.
- **[COUI](https://github.com/suqi8/coui)** — библиотека компонентов ColorOS 17 для Compose Multiplatform, на которой построены нативный UI XenonSU, скругления G2, шейдеры размытия и пружинная анимация.
- **[COUI-Kit](https://github.com/ItosEO/COUI-Kit)** — библиотека «жидкого стекла», преломления, контурной подсветки и тактильных анимаций для плавающей нижней панели навигации.
