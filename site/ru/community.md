# Сообщество

## Где нас найти

<div class="card-grid">

<div class="step-card">

### GitHub

Issues, пул-реквесты и релизы. Баг-репорт полезнее всего с версией менеджера, версией ядра и строкой
KMI (`adb shell uname -r`).

<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU">MineACEx/XenonSU</a>

</div>

<div class="step-card">

### Telegram

Анонсы релизов и общий чат.

<a class="pill VPButton brand" href="https://t.me/XenonSU_Chat">t.me/XenonSU_Chat</a>

</div>

<div class="step-card">

### Канал QQ

Для тех, кому не добраться до Telegram.

<a class="pill VPButton brand" href="https://pd.qq.com/s/evpofs2dgn?b=9">QQ 频道</a>

</div>

</div>

## Участие

Переводы, отчёты о совместимости модулей и правки документации — всё приветствуется. Менеджер под
GPL-3.0; внося вклад, вы соглашаетесь лицензировать работу на тех же условиях.

## Как сообщить об ошибке

Укажите:

1. версию менеджера (Настройки → О программе),
2. версию ядра (`adb shell uname -r`),
3. строку KMI, которую определил менеджер,
4. что вы ожидали и что произошло,
5. `adb logcat` вокруг сбоя, если он есть.

Не вставляйте в issue свой `boot.img` или полный дамп `logcat`: оба содержат идентификаторы,
которые вам вряд ли стоит публиковать.
