# Golden Apple Enchantments

[简体中文](README.md) · English · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/golden-apple-enchantments)

Seven enchantments let you turn a regular golden apple into an enchanted golden apple, change how much food it restores, and choose which effects it grants. With Enchant Absorption, you can also borrow enchantment levels from the apple you eat.

**This branch:** Minecraft 1.20.1 · Forge · Mod version 1.1.1

## Start with a regular golden apple

1. Enchant a **book** at an enchanting table for a chance to roll **Infusing**. The table does not offer Infusing directly on a regular golden apple.
2. Place a regular golden apple in the left anvil slot and the Infusing book in the right. Once you take the apple into your inventory, it converts into an **enchanted golden apple**. The conversion removes Infusing but keeps the custom name and any other enchantments.
3. Add compatible enchantments to the enchanted golden apple before eating it. For example, combine **Energetic** and **Glint** to get both Strength and Night Vision from one apple.

## Enchantments

| Enchantment | Effect |
| --- | --- |
| Infusing | Converts a regular golden apple into an enchanted golden apple. |
| Amplification | Extends the apple’s potion effects and boosts their strength based on enchantment level. |
| Energetic | Grants Strength, Speed, and Haste when eaten. |
| Glint | Grants Night Vision and Glowing when eaten. |
| Bountiful | Increases the hunger and saturation the apple restores. |
| Bane of Eden | A treasure curse that inflicts Hunger and Nausea when eaten. |
| **Enchant Absorption** | Grants a five-minute status effect that records the enchantments on the apple and their levels. It cannot be rolled at a normal enchanting table. |

**Amplification or Enchant Absorption?** Amplification boosts potion effects. Enchant Absorption affects enchantment levels instead: when the game checks an entity for a non-apple enchantment, it uses the higher of the equipped level and the recorded level. The levels do not add together. This does not enchant your equipment or make apple-specific enchantments work as equipment enchantments.

## Which enchantments conflict?

| Incompatible pair | What still works |
| --- | --- |
| Amplification ↔ Infusing | Only the combination is blocked. You can convert an apple with Infusing first, then add Amplification to the result. |
| Bane of Eden ↔ Bountiful | Bane of Eden can coexist with Amplification or Enchant Absorption. |

Both restrictions apply in either order. **A curse does not automatically conflict with a beneficial enchantment.**

## Advancements

- **Aura of Gold**: Convert a golden apple with Infusing in your inventory.
- **Overpowered**: Eat a regular or enchanted golden apple with at least three non-curse enchantments. Each enchantment counts once; an additional curse does not prevent the advancement. Enchant Absorption + Energetic + Glint is one qualifying combination.

**Mod ID:** `apple_enchantment` · **Author:** SuSen36 · **License:** [GPL-3.0](LICENSE) · [English changelog](changelog_en.txt)
