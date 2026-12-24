# Disabled Items

Switches items off for a modpack. List the items you do not want and they are gone: no recipes, no loot, no trades, no use, and hidden from the creative menu and recipe viewers.

- One list of single items, whole mods (`somemod:*`) or item tags (`#c:ingots/copper`).
- Removes every recipe whose result is a disabled item, of any recipe type, modded ones included.
- Removes them from all loot tables: chests, mob drops, block drops, fishing, archaeology.
- Removes villager and wandering trader trades that give or want them.
- Blocks using and placing them, with a message above the hotbar.
- Deletes them from player inventories, armour and off hand included, twice a second.
- A dropped one vanishes when a player walks over it.
- Hides them from creative tabs and creative search.
- Adds them to the `c:hidden_from_recipe_viewers` item tag, which JEI, EMI and REI leave out of their lists.
- Every part can be switched off on its own, and `/reload` picks up changes on the server.

This source builds the NeoForge and Fabric jars for Minecraft 26.4.1. No other mods are needed.

| Creative search without the mod | With netherite gear disabled |
| --- | --- |
| ![Creative search showing all netherite items](media/creative-vanilla.png) | ![Creative search with the netherite gear gone](media/creative-disabled.png) |

## Install

Put the jar for your loader in the server's `mods` folder. Put it on the client too for singleplayer, and to hide items from the creative menu. Everything else runs on the server.

## Config

Edit `config/disableditems.json`, then run `/reload` or restart. The file is made on first start, with an empty list. Ship it with your pack.

The creative menu does not follow `/reload`. It changes when you leave and rejoin the world, or on a server when you restart your game.

```json
{
  "items": ["minecraft:elytra", "somemod:*", "#c:ingots/copper"],
  "message": "This item is disabled in this modpack."
}
```

An option that is left out keeps its default.

| Option | Default | What it does |
| --- | --- | --- |
| `items` | `[]` | What to disable: an id (`minecraft:elytra`), every item of a mod (`somemod:*`) or an item tag (`#c:ingots/copper`). An id without a namespace means `minecraft:`. |
| `removeRecipes` | `true` | Removes every recipe whose result is disabled. |
| `hideFromCreative` | `true` | Removes them from creative tabs and search. Needs the mod and the config on the client. |
| `hideFromRecipeViewers` | `true` | Adds them to the `c:hidden_from_recipe_viewers` item tag. |
| `removeFromLoot` | `true` | Removes them from all loot tables. |
| `removeFromTrades` | `true` | Removes trades that give or want them. |
| `preventUse` | `true` | Right-click use and placing fail. |
| `removeFromInventories` | `true` | Deletes them from player inventories, armour and off hand, twice a second. |
| `preventPickup` | `true` | A dropped one vanishes when a player walks over it. |
| `message` | `"This item is disabled in this modpack."` | Shown above the hotbar when a player tries to use one. `""` shows nothing. |

A bad entry in `items` is skipped with a warning in the log. If the file cannot be read or is over 1 MB, nothing is disabled until it is fixed.

## Building

Needs JDK 25. The Minecraft and NeoForge versions are set in `gradle.properties`, the Fabric versions in `ports/26.4.1-fabric/gradle.properties`.

    ./gradlew build
    ./gradlew -p ports/26.4.1-fabric build

Each jar is written to `build/libs` of its own project.
