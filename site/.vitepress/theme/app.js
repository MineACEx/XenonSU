/*
 * Superellipse (G2) pill caps.
 *
 * corner-shape: squircle only reshapes the four corners of a rect. A pill's end is one half-arc
 * cap, which is still the G1 "straight edge (curvature 0) meets arc (curvature 1/r)" case, so it
 * has to be built explicitly.
 *
 * Superellipse in polar form, with the cap inscribed at radius r:
 *
 *   |x/r|^n + |y/r|^n = 1   =>   rho(phi) = r / (|cos phi|^n + |sin phi|^n)^(1/n)
 *
 * At phi = 0 the radius is r (the cap's outermost point, continuous with the top and bottom edges);
 * at phi = pi/2 it is also r (the straight edge starts). At 45deg it is 1.189r for n = 4, so the
 * corner bulges ~19% past a circular cap — that is where the "fuller, softer" silhouette comes from.
 *
 * n = 4 keeps curvature continuous from 0 on the edge up to the 45deg peak and back, i.e. G2.
 */

const N = 4          // G2; the value iOS 26 / ColorOS use
const STEPS = 40     // polygon sampling; 40 segments is visually smooth at button size

function capPath(w, h) {
  const r = h / 2
  const cxRight = w - r
  const cy = r
  let d = `M ${r.toFixed(2)} 0 L ${cxRight.toFixed(2)} 0`

  // Right cap: phi from -pi/2 to +pi/2
  for (let i = 0; i <= STEPS; i++) {
    const ph = -Math.PI / 2 + (i / STEPS) * Math.PI
    const p = Math.pow(Math.abs(Math.cos(ph)), N) + Math.pow(Math.abs(Math.sin(ph)), N)
    const rho = r / Math.pow(p, 1 / N)
    d += ` L ${(cxRight + rho * Math.cos(ph)).toFixed(2)} ${(cy + rho * Math.sin(ph)).toFixed(2)}`
  }

  d += ` L ${r.toFixed(2)} ${h}`

  // Left cap: phi from pi/2 to 3pi/2
  const cxLeft = r
  for (let i = 0; i <= STEPS; i++) {
    const ph = Math.PI / 2 + (i / STEPS) * Math.PI
    const p = Math.pow(Math.abs(Math.cos(ph)), N) + Math.pow(Math.abs(Math.sin(ph)), N)
    const rho = r / Math.pow(p, 1 / N)
    d += ` L ${(cxLeft + rho * Math.cos(ph)).toFixed(2)} ${(cy + rho * Math.sin(ph)).toFixed(2)}`
  }

  return `path("${d} Z")`
}

function smoothPill(el) {
  const w = el.offsetWidth
  const h = el.offsetHeight
  if (!w || !h) return

  // Only pills benefit: a rect with real corners gets the native corner-shape instead.
  const radius = parseFloat(getComputedStyle(el).borderTopLeftRadius) || 0
  if (radius < h / 2 - 1) return

  const p = capPath(w, h)
  el.style.clipPath = p
  el.style.webkitClipPath = p
}

let scheduled = false
function run() {
  scheduled = false
  document.querySelectorAll('.VPButton, .pill').forEach(smoothPill)
}

export function applySuperellipsePills() {
  // Coalesce the burst of mutations VitePress triggers on a route change.
  if (scheduled) return
  scheduled = true
  requestAnimationFrame(run)
}

// Re-measure when text or viewport changes the pill's size (locale switch, responsive breakpoints).
if (typeof window !== 'undefined' && 'ResizeObserver' in window) {
  new ResizeObserver(() => applySuperellipsePills()).observe(document.documentElement)
}
