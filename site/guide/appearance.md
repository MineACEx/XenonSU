# Appearance

The manager is themed with COUI, so its appearance settings are the ColorOS ones.

## Colour scheme

| Mode | Behaviour |
| :--- | :--- |
| System | follows the device |
| Light | always light |
| Dark | always dark |
| Monet (system / light / dark) | derives the palette from your wallpaper |

AMOLED black is available as a separate dark variant: true black surfaces, which saves power on an
OLED panel.

## Key colour

When you do not want Monet's palette, set a key colour and the whole manager derives from it. The
default is the spectrum cyan-to-violet the app icon uses.

**Accent follows the icon** is a separate switch. Turn it on and the hero card, the switches, the
sliders, the primary tags and the primary buttons take their colour from the launcher mark you
picked, while cards, backgrounds and the light/dark ladder stay exactly as the theme built them.
It is absent for the spectrum mark, which has no single colour to follow.

## Palette style and spec

Four palette styles are exposed — tonal spot, neutral, vibrant, expressive — and two Material colour
spec versions. Most people never need them; they exist because the manager already derives its
colours with the same code the rest of the system uses.

## Radiance

This is the first rule of the ColorOS 17 fluid design language: light follows the interaction rather
than decorating it.

Two places carry it:

- **Top and bottom bars.** As content slides underneath, the bar samples what is behind it and
  changes how strongly it refracts as the page scrolls. You can tell there is more below without the
  labels ever losing contrast. It is not a fixed translucent slab — at rest it is nearly absent, and
  it only surfaces once you move.
- **Press feedback.** A control gathers a soft light on itself when pressed; the light tracks your
  finger and disperses on release. It tells you what you hit, instead of just darkening a colour.

Radiance can be switched off entirely. Off means flat surfaces and a measurable drop in GPU work,
which is worth doing on a low-end device or in battery saver.

## Fluid motion and soft feedback

The other two rules of the same design language:

- **Fluid motion** is continuous end to end: page transitions, list expansion and switch throws all
  use one timing curve — fast out, slow in, a slight settle at the end — so a motion finishes
  where the next one begins rather than restarting.
- **Soft feedback** makes a control follow the hand: it compresses on press, stretches on drag and
  springs back on release. It is computed from your gesture, not played back at a fixed duration.

## Launcher icon

Four icon colours, each with a light and a dark variant. The manager enables the matching launcher
alias, so the home screen icon follows the one you pick rather than waiting for a reinstall.
