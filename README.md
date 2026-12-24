# Super Saturation (unofficial NeoForge 1.21.1 port)

Lets saturation go above Minecraft's cap, so filling food isn't wasted. Handy with mods like HarvestCraft, whose foods give much more hunger and saturation than vanilla ones.

**Minecraft 1.21.1 · NeoForge 21.1+**

Super Saturation is made by **ArcAios26**. This is an unofficial port of the [original mod](https://github.com/ArcAios26/supersaturation) ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/super-saturation)), which stops at 1.20.1 on GitHub. Please report problems with this port here, not to the original author. If an official 1.21.1 version comes out, use that instead.

## How it works

When you eat something with more saturation than you have room for, the extra is stored and topped back up as you use saturation.

## What changed in the port

- Moved from Forge 1.20.1 to NeoForge 1.21.1, including player data, networking and config.
- Overflow is measured from what eating actually added, so foods that don't really feed you no longer give free saturation.

## Configuration

| Setting | Default | Meaning |
|---|---|---|
| `canGainWhileOverSaturated` | false | Keep gaining extra saturation while you still have some stored |
| `canHungerOverflow` | false | Also keep hunger above the cap |
| `hungerOverflowtoSaturation` | true | Turn that extra hunger into saturation |

## Building

Needs JDK 21. Run `./gradlew build`; the jar lands in `build/libs/`.

## Credits and license

Original mod by ArcAios26. MIT, see [LICENSE.md](LICENSE.md).
