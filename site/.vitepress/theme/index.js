import DefaultTheme from 'vitepress/theme'
import './custom.css'
import { applySuperellipsePills } from './app.js'

export default {
  extends: DefaultTheme,
  setup() {
    if (typeof window === 'undefined') return
    // Runs after each navigation; VitePress swaps the page without a full reload.
    if (document.readyState !== 'loading') applySuperellipsePills()
    else document.addEventListener('DOMContentLoaded', applySuperellipsePills)
    window.addEventListener('load', applySuperellipsePills)
    // VitePress emits this once a client-side route render finishes.
    if (window.__VP_HASH_MAP__ === undefined) {
      const observer = new MutationObserver(() => applySuperellipsePills())
      observer.observe(document.body, { childList: true, subtree: true })
    }
  },
}
