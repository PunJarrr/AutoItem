<h1 align="center">AutoItem</h1>

<p align="center">
  <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/paper_vector.svg" alt="paper">
  <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/purpur_vector.svg" alt="purpur">
  <img src="docs/badges/folia.svg" alt="folia">
  <br>
  <a href="https://modrinth.com/plugin/autoitem">
    <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy-minimal/available/modrinth_vector.svg" alt="modrinth">
  </a>
  <a href="https://hangar.papermc.io/PunJarrr/AutoItem">
    <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy-minimal/available/hangar_vector.svg" alt="hangar">
  </a>
</p>

<p align="center">
  Ran out of blocks mid-build? Ate your last steak in a fight?<br>
  <b>AutoItem</b> refills your hand with the same item from your inventory the moment you use up the last one.
</p>

<p align="center">
  <img src="docs/demo/building.gif" alt="Placing the last planks refills the slot" width="640">
</p>

## ✨ Features

- **Blocks:** any block, redstone dust, seeds, torches
- **Food and drinks:** food, potions, honey, milk and stews. The empty bowl or bottle goes into your inventory, not your hand.
- **Buckets:** emptying a water or lava bucket, or filling your last empty one
- **Throwables:** snowballs, eggs, ender pearls, splash potions, XP bottles, wind charges
- **Right-click items:** spawn eggs, boats, minecarts, bone meal, fireworks (also while flying with an elytra), end crystals, item frames, leads, name tags, feeding animals
- **Arrows:** the last arrow or rocket in the hand opposite your bow or crossbow
- **Broken tools** *(off by default):* replaced by the same tool, with matching enchantments when you have one
- **Dropping** *(off by default, coming in 1.1.0):* Q on your last item, or Ctrl+Q on the whole stack
- **Main hand and offhand**, from the main inventory first, then the hotbar
- **Only identical items:** a Speed potion only refills from Speed potions, a named or enchanted item only from an identical one
- **Stays out of your way:** swapping hands, inventory clicks and totems never trigger a refill
- **Feedback:** a quiet pickup sound and an action-bar message, both optional

<table>
  <tr>
    <td align="center"><img src="docs/demo/eating.gif" alt="Eating" width="260"><br>Eating</td>
    <td align="center"><img src="docs/demo/throwing.gif" alt="Throwing" width="260"><br>Throwing</td>
    <td align="center"><img src="docs/demo/bucket.gif" alt="Buckets" width="260"><br>Buckets</td>
  </tr>
</table>

## 📦 Supported Versions

| Server | Minecraft |
|---|---|
| Paper | 1.21 – 26.3 |
| Purpur and other Paper forks | 1.21 – 26.3 |
| Folia | 1.21.4 – 26.3 |

One jar for all of them. Needs Java 21 or newer. Spigot and CraftBukkit are not supported yet.

## 📄 Installation

1. Download the jar from [Modrinth](https://modrinth.com/plugin/autoitem), [Hangar](https://hangar.papermc.io/PunJarrr/AutoItem) or the [GitHub releases](https://github.com/PunJarrr/AutoItem/releases)
2. Put it in your server's `plugins` folder
3. Restart the server

## ⚙️ Configuration

Everything is in `plugins/AutoItem/config.yml`, and every option is explained in the file. Run `/autoitem reload` after editing.

| Trigger (`triggers.*`) | Default | Refills after |
|---|---|---|
| `block-place` | on | placing blocks |
| `consume` | on | eating and drinking |
| `buckets` | on | emptying and filling buckets |
| `throwables` | on | throwing snowballs, eggs, pearls, potions and more |
| `right-click` | on | spawn eggs, boats, bone meal, fireworks, feeding animals... |
| `bows` | on | shooting the last arrow or rocket |
| `tool-break` | off | a tool breaking |
| `drop` | off | dropping the last item with Q, or the stack with Ctrl+Q |

You can also ignore items (by name or `#tag`), turn off the hotbar as a source, disable worlds, and change the sound, the action-bar message and every other message ([MiniMessage](https://docs.papermc.io/adventure/minimessage/format/)).

## 📚 Commands & Permissions

| Command | Permission | Default | Description |
|---|---|---|---|
| `/autoitem toggle` | `autoitem.toggle` | everyone | Turn refills on or off for yourself |
| `/autoitem reload` | `autoitem.reload` | op | Reload `config.yml` |
| | `autoitem.use` | everyone | Needed for refills to happen |

## 📊 Metrics

AutoItem sends anonymous usage statistics to [bStats](https://bstats.org/plugin/bukkit/AutoItem/35427): server count, Minecraft version, server software, and which triggers are on. Turn it off with `metrics: false` in `config.yml`, or for every plugin in `plugins/bStats/config.yml`.

## 🛠️ Building

```bash
./gradlew build
```

The jar is `build/libs/AutoItem-<version>.jar`. `./gradlew runServer` starts a Paper 26.3 test server; [CLAUDE.md](CLAUDE.md) lists the other test servers and the bot tests. How the plugin works, and the rules every change must keep, are in [docs/SPEC.md](docs/SPEC.md).

## 💬 Feedback

Found a bug or have an idea? [Open an issue](https://github.com/PunJarrr/AutoItem/issues).

## License

[MIT](LICENSE)
