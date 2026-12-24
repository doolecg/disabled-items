<h1 align="center"><a href="https://www.curseforge.com/minecraft/mc-mods/disabled-items"><img src="media/banner.png" alt="Disabled Items"></a></h1>

<p align="center">For modpack authors. List the items you do not want, and they are gone from the pack.</p>

<p align="center">
<a href="https://www.curseforge.com/minecraft/mc-mods/disabled-items"><img src="https://img.shields.io/curseforge/dt/1855744?style=flat-square&label=downloads&labelColor=0f1113&color=FF5555" alt="Downloads on CurseForge"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/disabled-items/files"><img src="https://img.shields.io/badge/Minecraft-26.4.1-FF5555?style=flat-square&labelColor=0f1113" alt="Minecraft 26.4.1"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/licence-MIT-FF5555?style=flat-square&labelColor=0f1113" alt="MIT licence"></a>
</p>

<table>
<tr>
<td width="50%"><img src="media/creative-vanilla.png" alt="Creative search showing all netherite items"></td>
<td width="50%"><img src="media/creative-disabled.png" alt="Creative search with the netherite gear gone"></td>
</tr>
<tr>
<td>Without the mod</td>
<td>With netherite gear disabled</td>
</tr>
</table>

## What it does to a disabled item

| | |
| --- | --- |
| **Recipes** | Every recipe that makes it is removed, modded recipe types included. |
| **Loot** | It is gone from chests, mob drops, block drops, fishing and archaeology. |
| **Trades** | Villagers and wandering traders no longer give or want it. |
| **Use** | Using and placing it fail, with a message above the hotbar. |
| **Inventories** | It is deleted from players twice a second, armour and off hand included. |
| **Pickup** | A dropped one vanishes when a player walks over it. |
| **Menus** | It is hidden from creative tabs and search, and from JEI, EMI and REI through the `c:hidden_from_recipe_viewers` tag. |

Each part can be switched off on its own.

![The message a player sees](media/use-blocked.jpg)

## Quick start

Start the game once, then edit `config/disableditems.json` and run `/reload`:

```json
{
  "items": ["minecraft:elytra", "somemod:*", "#c:ingots/copper"],
  "message": "This item is disabled in this modpack."
}
```

That is one item, everything from a mod, and an item tag. Ship the file with your pack.

## Config

Edit `config/disableditems.json`, then run `/reload` or restart. The file is made on first start, with an empty list. Ship it with your pack.

The creative menu does not follow `/reload`. It changes when you leave and rejoin the world, or on a server when you restart your game.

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

## Download

Get it from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/disabled-items/files). Put it on the server, and on the client too for singleplayer and to hide items from the creative menu. No other mods are needed.

| Minecraft | Fabric | NeoForge | Forge |
| --- | :---: | :---: | :---: |
| 26.4.1 | Yes | Yes | |
| 26.4 | Yes | Yes | |
| 26.3 | Yes | Yes | Yes |
| 26.2 | Yes | Yes | Yes |
| 26.1.2 | Yes | Yes | Yes |
| 1.21.1 | Yes | Yes | Yes |

This repository holds the source of the 26.4.1 jars, version 1.0.1.

## Building

Needs JDK 25. The Minecraft and NeoForge versions are set in `gradle.properties`, the Fabric versions in `ports/26.4.1-fabric/gradle.properties`.

    ./gradlew build
    ./gradlew -p ports/26.4.1-fabric build

Each jar is written to `build/libs` of its own project.

## Licence

[MIT](LICENSE). Use it in any modpack.
