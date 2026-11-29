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

## Palette style and spec

Four palette styles are exposed — tonal spot, neutral, vibrant, expressive — and two Material colour
spec versions. Most people never need them; they exist because the manager already derives its
colours with the same code the rest of the system uses.

## Motion

Two switches matter:

- **Frosted effects** — the blur behind top bars and bottom bars. Off means flat surfaces and a
  measurable drop in GPU work.
- **Navigation badge** — counts on the bottom bar.

## Launcher icon

Four icon colours, each with a light and a dark variant. The manager enables the matching launcher
alias, so the home screen icon follows the one you pick rather than waiting for a reinstall.
