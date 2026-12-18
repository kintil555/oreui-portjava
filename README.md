# Ore UI Port (Java Edition, Fabric, Minecraft 26.4)

Brings the look of Bedrock's Ore UI to the Java Edition survival inventory, with no embedded
browser (no Chromium, no JavaScript engine).

## What is ported

The [Mojang/ore-ui](https://github.com/Mojang/ore-ui) repository contains the **React Facet**
libraries only: an observable state model and a custom React renderer. It does not contain
Bedrock's menus, textures or theme. This mod therefore ports the architecture and recreates the
visual style natively:

| Ore UI / React Facet | This mod |
| --- | --- |
| `Facet`, `createFacet`, `useFacetMap`, combine | `core.Facet`, `Facets.create/map/combine` |
| Batching scheduler (no glitchy intermediate values) | `core.Scheduler` |
| Elements with style props bound to facets | `core.Node` and `core.Style` (flexbox subset) |
| Gameface DOM rendering | `core.UiRoot` painting through `core.Canvas` |
| Ore UI dark theme | `client.OreTheme` |

`core` has no Minecraft dependency and is covered by `./gradlew coreTest`.

## Features

- Survival inventory redrawn in the Ore UI style (panel, inset slots, portrait well).
- Facet-driven stats card (health, food, armor, level, bars) laid out by the port's layout engine.
- Interactions modeled on Ore UI: animated hover, pressed state, click fires on release over the same
  button (drag off to cancel), vanilla click sound, tooltips after a short delay (kept on screen,
  drawn above everything), and a collapsible stats section whose state is remembered per session.
- Icons from the [Ore UI Icon Pack](https://github.com/ninsent/Ore-UI-theme-pack) (MIT): a health status icon that switches with a facet, and a settings button that opens Options. Icons are 16x16 PNGs in `assets/oreui_port/textures/gui/icons/`; add more by dropping a file there and using `Node.icon("name")`.
- Global Ore UI restyle via mixins, using the `OreStyle` renderer ported from the Vlown Ore UI screens: raised buttons with a lip (green primary for Done), Ore sliders, a light title bar over a dark window on titled screens (Options and sub-screens), sunken list wells, thin separators, and a dimmed title panorama.
- Vanilla logic is untouched: the screen subclasses `InventoryScreen`, so slots, recipe book,
  shift-click and effects behave exactly as in vanilla.

Not covered yet: keyboard and gamepad focus navigation of the card (Ore UI has it; vanilla uses arrow keys and Tab for slots, so it needs its own design), creative inventory, other container screens, Bedrock textures and sounds.
Disable at launch with `-Doreui.enabled=false`.

## Build

JDK 25. The Gradle wrapper is included. Every push is built by GitHub Actions; tagging `vX.Y.Z` publishes the jar as a Release.
Check `gradle.properties` against https://fabricmc.net/develop for the current Loom and Loader versions.

    ./gradlew build        # also runs coreTest
    ./gradlew runClient

## Reading the game code

    scripts/decompile.sh   # downloads the 26.4 jar, decompiles the GUI packages with Vineflower into ./decompiled

Decompiled output is Mojang code and is git-ignored.

## License

MIT. See `NOTICE` for the Ore UI attribution.
