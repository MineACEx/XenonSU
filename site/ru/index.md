---
layout: home

hero:
  name: XenonSU
  text: Root в цветах ColorOS
  tagline: Root-решение на базе KernelSU, весь менеджер которого нарисован библиотекой компонентов ColorOS 17 — то же ядро, тот же формат модулей, интерфейс, принадлежащий вашему телефону.
  image:
    src: /logo.svg
    alt: XenonSU
  actions:
    - theme: brand
      text: Начать
      link: /ru/guide/what-is-xenonsu
    - theme: alt
      text: Загрузка
      link: /ru/download
    - theme: alt
      text: GitHub
      link: https://github.com/MineACEx/XenonSU
---

<div class="feature-grid">

<div class="card feature-card">
<img class="feature-icon" src="/icons/kernel.svg" alt="" />
<h3>На уровне ядра, а не обёртка</h3>
<p>XenonSU использует тот же ABI supercall и тот же формат модулей, что и KernelSU. Модули, профили приложений, совместимость с su и список разрешений ведут себя точно так же, как в upstream — расхождение только визуальное.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme.svg" alt="" />
<h3>ColorOS 17 целиком</h3>
<p>Каждый экран построен на COUI — порте языка дизайна ColorOS 17 для Compose Multiplatform. Карточки используют непрерывную кривизну G2, панели размывают то, что прокручивается под ними, а элементы отвечают на нажатие системной пружиной.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme2.svg" alt="" />
<h3>Светлая, тёмная и Monet</h3>
<p>Системная, светлая и тёмная схемы, чистый чёрный AMOLED и динамический цвет Monet из обоев — плюс собственный ключевой цвет, когда акцент должен быть вашим.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/module.svg" alt="" />
<h3>LKM от Android 12 до 17</h3>
<p>Встроенный ksud несёт предсобранные модули ядра для восьми KMI, от <code>android12-5.10</code> до <code>android17-6.18</code>, поэтому образ ядра, пришедший по OTA, можно пропатчить, не трогая системный раздел.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/lang.svg" alt="" />
<h3>Не один язык</h3>
<p>Английский, упрощённый и традиционный китайский, японский и русский поставляются полностью, с переключателем языка на каждой странице. Строки лежат в файлах по локалям, поэтому новый язык — это перевод, а не правка кода.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/license.svg" alt="" />
<h3>GPL-3.0, как в upstream</h3>
<p>XenonSU распространяется по GPL-3.0, точно как KernelSU. Исходники открыты, сборка воспроизводима, а любая бинарная поставка сопровождается соответствующим исходным кодом.</p>
</div>

</div>

## Зачем ещё один менеджер

Менеджер KernelSU сделан добротно, но выглядит как обычное Android-приложение. На устройстве с ColorOS это читается как гость: система рисует округлые, матовые, мягко освещённые поверхности, а менеджер рядом рисует карточки Material.

XenonSU не трогает ядро и пересобирает менеджер на [COUI](https://github.com/suqi8/coui) — библиотеке, которая переносит цвета, метрики, кривые анимации и отклик на нажатие ColorOS 17 в Compose Multiplatform. В результате менеджер не выглядит вклеенным.

## Что остаётся прежним

В том, как работает root, ничего не меняется:

- интерфейс ядра — ABI `supercall` из upstream KernelSU;
- `ksud` сохраняет свой контракт, модули ставятся в `/data/adb/modules` как всегда;
- профили приложений, список разрешений, совместимость с `su` и работа с SELinux не изменены;
- модули, написанные для KernelSU, работают без правок.

Если модуль работает на KernelSU, он работает и здесь. Разница — только в том, на что вы смотрите.
