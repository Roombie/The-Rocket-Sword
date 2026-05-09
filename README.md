# The Rocket Sword Mod

**Version:** 1.0.0  
**Minecraft:** 1.21.1  
**Mod Loader:** NeoForge 21.1.227  
**Author:** Roombie  
**Credits:** Dexnauter — Brainstorming, SFX and Testing

---

> *A gift to one of my best online friends ever. Happy Birthday bro!*

---

## What is this mod?

The Rocket Sword Mod adds a single powerful weapon to the game — the **Rocket Sword**. It lets you dash through the air, fire explosive rockets, and rocket-jump your way through any situation. Simple concept, a lot of fun.

---

## The Rocket Sword

### How to use
| Input | Action |
|---|---|
| **Tap** (right-click, release quickly) | Dash forward in the direction you're looking |
| **Hold** (right-click, charge up) | Fire a rocket projectile with recoil that launches you back |
| **Left-click** (melee) | Small launch boost in your look direction |

- **5 second cooldown** after each use
- Each use drains **durability** (dash: -2, rocket: -5)
- The sword visually breaks during cooldown and returns to normal when ready

### Crafting Recipe
```
[        Blaze Rod        ]
[ Firework | Fire Charge | Firework ]
[       Diamond Sword     ]
```

Requires mid-to-late game materials — you'll need to raid a Nether fortress before you can craft this.

---

## Enchantments

The Rocket Sword supports all standard sword enchantments (Sharpness, Mending, Unbreaking, etc.) plus **5 custom enchantments**:

| Enchantment | Max Level | Effect |
|---|---|---|
| **Afterburner** | III | Reduces cooldown by 0.5s per level |
| **Overdrive** | III | Increases dash and rocket power by 50% per level |
| **Warhead** | III | Increases explosion radius by 0.5 per level |
| **Heatseeker** | III | Rocket locks onto the nearest hostile mob and steers toward it |
| **Zero-G** | I | Negates fall damage after a dash or rocket launch |

> **Note:** Without Zero-G, you will take fall damage from your own rockets. Get the enchantment.

### Commands
```
/enchant @s rocketswordmod:afterburner 3
/enchant @s rocketswordmod:overdrive 3
/enchant @s rocketswordmod:warhead 3
/enchant @s rocketswordmod:heatseeker 3
/enchant @s rocketswordmod:zero_g 1
```

---

## Language Support

| Language | Locale |
|---|---|
| English | `en_us` |
| Spanish (Argentina) | `es_ar` |
| Spanish (Chile) | `es_cl` |
| Spanish (Colombia) | `es_co` |
| Spanish (Spain) | `es_es` |
| Spanish (Mexico) | `es_mx` |
| Spanish (Uruguay) | `es_uy` |
| Spanish (Venezuela) | `es_ve` |

---

## Installation

1. Install [NeoForge 21.1.227](https://neoforged.net/) for Minecraft 1.21.1
2. Drop `rocketswordmod-1.0.0.jar` into your `mods/` folder
3. Launch the game and craft your sword

---

## Building from Source

```bash
./gradlew build
```

If you run into missing libraries or dependency issues:
```bash
./gradlew --refresh-dependencies
./gradlew clean build
```

The built jar will be in `build/libs/`.

---

## Resources

- [NeoForge Documentation](https://docs.neoforged.net/)
- [NeoForge Discord](https://discord.neoforged.net/)

---

## License

© 2025 Roombie. You are free to include this mod in modpacks as long as you credit the author and link to the original Modrinth page. Please do not reupload or redistribute the mod files directly.
