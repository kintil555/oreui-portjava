# Ore UI Port (Java Edition, Fabric, Minecraft 26.4)

Brings the look of Bedrock's Ore UI to Java Edition menus, with no embedded browser (no Chromium,
no JavaScript engine). Every vanilla widget is redrawn natively in the Ore UI style through mixins.
Vanilla logic is untouched, so screens behave exactly as before; only the visuals change.

## Widgets restyled

| Vanilla widget | Ore UI look |
| --- | --- |
| Button | Raised button with a lip. Variants by label: green **primary** (Done, Yes, Play, Create, Save, Select, Return to Game), red **destructive** (Delete, Quit, Disconnect), light **secondary** (everything else), dark **icon** buttons |
| On/Off cycle button | Labelled row with an Ore switch (green bar when on, grey ring when off) |
| Other cycle button | Secondary button showing `Name: Value` |
| Slider | Label on top, sunken track with green fill, raised handle |
| Checkbox | Sunken box, green face and white tick when selected |
| Text field | Sunken well, white outline when focused |
| Tabs | Selected tab light and sunken, others dark and raised |
| Scrollbar | Sunken track with a light thumb |
| Selection lists | Sunken dark well and thin separators |
| Screen with a title | Light title bar over a dark window, dark title text |
| Tooltips | Flat dark box with a lighter border |
| Title screen | Dimmed panorama |

## Architecture

The [Mojang/ore-ui](https://github.com/Mojang/ore-ui) repository contains the **React Facet**
libraries only: an observable state model and a custom React renderer. It does not contain
Bedrock's menus, textures or theme. `core` ports the Facet model, scheduler and a small flexbox
layout engine to Java with no Minecraft dependency (covered by `./gradlew coreTest`); `client.OreStyle`
and `client.OreButtons` recreate the visual style natively.

Disable at launch with `-Doreui.enabled=false`.

Not covered yet: segmented chips for multi-value cycle buttons, a Bedrock-style title screen layout,
sidebar-and-panel Options layout.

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
