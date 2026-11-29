import { defineConfig } from 'vitepress'

// XenonSU documentation site.
//
// Mirrors the shape of kernelsu.org: VitePress, many locales, a sidebar of guides and a full-page
// home. The visual layer is the ColorOS 17 language the manager itself uses.
//
// Adding a language is two steps and no code: drop a folder that mirrors the root layout, then add
// one entry to `locales` below. Every string outside the .md files (nav, sidebar, footer, doc
// footer) is translated in that entry.

const SITE = 'A KernelSU-based root solution with a ColorOS 17 interface.'
const REPO = 'https://github.com/MineACEx/XenonSU'

// The guide sidebar is identical in shape for every locale; only the labels differ. Building it
// from a table keeps five locales from drifting apart.
function sidebar(labels, prefix) {
  return [
    {
      text: labels.introduction,
      items: [
        { text: labels.whatIs, link: `${prefix}/guide/what-is-xenonsu` },
        { text: labels.installation, link: `${prefix}/guide/installation` },
        { text: labels.lkm, link: `${prefix}/guide/lkm` },
      ],
    },
    {
      text: labels.using,
      items: [
        { text: labels.modules, link: `${prefix}/guide/modules` },
        { text: labels.superuser, link: `${prefix}/guide/superuser` },
        { text: labels.appearance, link: `${prefix}/guide/appearance` },
      ],
    },
    {
      text: labels.more,
      items: [
        { text: labels.faq, link: `${prefix}/guide/faq` },
        { text: labels.build, link: `${prefix}/guide/build` },
      ],
    },
  ]
}

const en = {
  label: 'English',
  lang: 'en-US',
  description: SITE,
  themeConfig: {
    nav: [
      { text: 'Guide', link: '/guide/what-is-xenonsu' },
      { text: 'Download', link: '/download' },
      { text: 'Community', link: '/community' },
    ],
    sidebar: {
      '/guide/': sidebar(
        {
          introduction: 'Introduction',
          whatIs: 'What is XenonSU',
          installation: 'Installation',
          lkm: 'LKM mode',
          using: 'Using it',
          modules: 'Modules',
          superuser: 'Superuser',
          appearance: 'Appearance',
          more: 'More',
          faq: 'FAQ',
          build: 'Build from source',
        },
        '',
      ),
    },
    footer: {
      message: 'Released under the GPL-3.0 License.',
      copyright: 'Copyright © 2026 XenonSU contributors',
    },
    editLink: { pattern: `${REPO}/edit/main/site/:path`, text: 'Edit this page on GitHub' },
    docFooter: { prev: 'Previous', next: 'Next' },
    outline: { label: 'On this page', level: [2, 3] },
    returnToTopLabel: 'Back to top',
    sidebarMenuLabel: 'Menu',
    darkModeSwitchLabel: 'Appearance',
    lastUpdatedText: 'Last updated',
  },
}

const zhCN = {
  label: '简体中文',
  lang: 'zh-CN',
  description: '一个基于 KernelSU 的 root 方案，管理器使用 ColorOS 17 组件库绘制。',
  themeConfig: {
    nav: [
      { text: '指南', link: '/zh/guide/what-is-xenonsu' },
      { text: '下载', link: '/zh/download' },
      { text: '社区', link: '/zh/community' },
    ],
    sidebar: {
      '/zh/guide/': sidebar(
        {
          introduction: '开始之前',
          whatIs: 'XenonSU 是什么',
          installation: '安装',
          lkm: 'LKM 模式',
          using: '使用',
          modules: '模块',
          superuser: '超级用户',
          appearance: '外观',
          more: '更多',
          faq: '常见问题',
          build: '从源码构建',
        },
        '/zh',
      ),
    },
    footer: {
      message: '在 GPL-3.0 许可证下发布。',
      copyright: 'Copyright © 2026 XenonSU 贡献者',
    },
    editLink: { pattern: `${REPO}/edit/main/site/:path`, text: '在 GitHub 中编辑本页' },
    docFooter: { prev: '上一篇', next: '下一篇' },
    outline: { label: '本页目录', level: [2, 3] },
    returnToTopLabel: '回到顶部',
    sidebarMenuLabel: '菜单',
    darkModeSwitchLabel: '主题',
    lastUpdatedText: '最后更新',
  },
}

const zhTW = {
  label: '繁體中文',
  lang: 'zh-TW',
  description: '一個基於 KernelSU 的 root 方案，管理器使用 ColorOS 17 元件庫繪製。',
  themeConfig: {
    nav: [
      { text: '指南', link: '/zh-TW/guide/what-is-xenonsu' },
      { text: '下載', link: '/zh-TW/download' },
      { text: '社群', link: '/zh-TW/community' },
    ],
    sidebar: {
      '/zh-TW/guide/': sidebar(
        {
          introduction: '開始之前',
          whatIs: 'XenonSU 是什麼',
          installation: '安裝',
          lkm: 'LKM 模式',
          using: '使用',
          modules: '模組',
          superuser: '超級使用者',
          appearance: '外觀',
          more: '更多',
          faq: '常見問題',
          build: '從原始碼建置',
        },
        '/zh-TW',
      ),
    },
    footer: {
      message: '在 GPL-3.0 授權條款下發佈。',
      copyright: 'Copyright © 2026 XenonSU 貢獻者',
    },
    editLink: { pattern: `${REPO}/edit/main/site/:path`, text: '在 GitHub 中編輯本頁' },
    docFooter: { prev: '上一篇', next: '下一篇' },
    outline: { label: '本頁目錄', level: [2, 3] },
    returnToTopLabel: '回到頂端',
    sidebarMenuLabel: '選單',
    darkModeSwitchLabel: '主題',
    lastUpdatedText: '最後更新',
  },
}

const jaJP = {
  label: '日本語',
  lang: 'ja-JP',
  description: 'KernelSU ベースの root ソリューション。マネージャーは ColorOS 17 のコンポーネントで描画されています。',
  themeConfig: {
    nav: [
      { text: 'ガイド', link: '/ja/guide/what-is-xenonsu' },
      { text: 'ダウンロード', link: '/ja/download' },
      { text: 'コミュニティ', link: '/ja/community' },
    ],
    sidebar: {
      '/ja/guide/': sidebar(
        {
          introduction: 'はじめに',
          whatIs: 'XenonSU とは',
          installation: 'インストール',
          lkm: 'LKM モード',
          using: '使い方',
          modules: 'モジュール',
          superuser: 'スーパーユーザー',
          appearance: '外観',
          more: 'その他',
          faq: 'よくある質問',
          build: 'ソースからビルド',
        },
        '/ja',
      ),
    },
    footer: {
      message: 'GPL-3.0 ライセンスで公開されています。',
      copyright: 'Copyright © 2026 XenonSU コントリビューター',
    },
    editLink: { pattern: `${REPO}/edit/main/site/:path`, text: 'GitHub でこのページを編集' },
    docFooter: { prev: '前へ', next: '次へ' },
    outline: { label: '目次', level: [2, 3] },
    returnToTopLabel: 'トップへ戻る',
    sidebarMenuLabel: 'メニュー',
    darkModeSwitchLabel: '外観',
    lastUpdatedText: '最終更新',
  },
}

const ruRU = {
  label: 'Русский',
  lang: 'ru-RU',
  description: 'Root-решение на базе KernelSU; менеджер отрисован компонентами ColorOS 17.',
  themeConfig: {
    nav: [
      { text: 'Руководство', link: '/ru/guide/what-is-xenonsu' },
      { text: 'Загрузка', link: '/ru/download' },
      { text: 'Сообщество', link: '/ru/community' },
    ],
    sidebar: {
      '/ru/guide/': sidebar(
        {
          introduction: 'Введение',
          whatIs: 'Что такое XenonSU',
          installation: 'Установка',
          lkm: 'Режим LKM',
          using: 'Использование',
          modules: 'Модули',
          superuser: 'Суперпользователь',
          appearance: 'Оформление',
          more: 'Другое',
          faq: 'Вопросы и ответы',
          build: 'Сборка из исходников',
        },
        '/ru',
      ),
    },
    footer: {
      message: 'Распространяется по лицензии GPL-3.0.',
      copyright: 'Copyright © 2026 участники XenonSU',
    },
    editLink: { pattern: `${REPO}/edit/main/site/:path`, text: 'Редактировать на GitHub' },
    docFooter: { prev: 'Назад', next: 'Вперёд' },
    outline: { label: 'Содержание', level: [2, 3] },
    returnToTopLabel: 'Наверх',
    sidebarMenuLabel: 'Меню',
    darkModeSwitchLabel: 'Тема',
    lastUpdatedText: 'Обновлено',
  },
}

export default defineConfig({
  title: 'XenonSU',
  description: SITE,

  // GitHub Pages serves this repository from https://mineacex.github.io/XenonSU/, i.e. a
  // SUBPATH, not a domain root. Without base, every asset URL is emitted as /assets/..., which
  // resolves to mineacex.github.io/assets/ and 404s - the page then renders as raw HTML with no
  // CSS. VitePress prefixes all of them with this value, and the router uses it too.
  //
  // When a custom domain is attached later, its CNAME makes the site a root deployment again, so
  // this has to become '/' at the same time.
  base: '/XenonSU/',

  cleanUrls: true,
  lastUpdated: true,

  head: [
    ['link', { rel: 'icon', href: '/XenonSU/logo.svg' }],
    ['meta', { name: 'theme-color', content: '#4FC3F7' }],
    ['meta', { property: 'og:type', content: 'website' }],
    ['meta', { property: 'og:title', content: 'XenonSU' }],
    ['meta', { property: 'og:description', content: SITE }],
    [
      'script',
      {},
      [
        '(function () {',
        '  try {',
        "    var saved = localStorage.getItem('xenonsu-locale');",
        '    if (saved) return;',
        "    var p = location.pathname.replace(/\\/index\\.html$/, '/');",
        "    if (p !== '/XenonSU/' && p !== '/XenonSU') return;",
        "    var want = (navigator.languages || [navigator.language || 'en']).map(function (l) {",
        "      return String(l).toLowerCase();",
        '    });',
        '    var map = [',
        "      ['zh-tw', '/XenonSU/zh-TW/'],",
        "      ['zh-hk', '/XenonSU/zh-TW/'],",
        "      ['zh-hant', '/XenonSU/zh-TW/'],",
        "      ['zh', '/XenonSU/zh/'],",
        "      ['ja', '/XenonSU/ja/'],",
        "      ['ru', '/XenonSU/ru/']",
        '    ];',
        '    for (var i = 0; i < want.length; i++) {',
        '      for (var j = 0; j < map.length; j++) {',
        '        if (want[i].indexOf(map[j][0]) === 0) {',
        "          if (map[j][1].indexOf('/zh/') === 0 && want[i].indexOf('zh-tw') === 0) continue;",
        '          location.replace(map[j][1]);',
        '          return;',
        '        }',
        '      }',
        '    }',
        '  } catch (e) {}',
        '})();',
      ].join('\n'),
    ],
  ],

  locales: {
    root: en,
    zh: zhCN,
    'zh-TW': zhTW,
    ja: jaJP,
    ru: ruRU,
  },

  themeConfig: {
    logo: '/logo.svg',
    siteTitle: 'XenonSU',
    socialLinks: [{ icon: 'github', link: REPO }],
  },
})
