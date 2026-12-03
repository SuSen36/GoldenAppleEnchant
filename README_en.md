# Golden Apple Enchantments

[简体中文](README.md) · English · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/golden-apple-enchantments)

Seven enchantments let you turn a regular golden apple into an enchanted golden apple, change how much food it restores, and choose which effects it grants. With Enchant Absorption, you can also borrow enchantment levels from the apple you eat.

**This branch:** Minecraft 1.19.2 · Forge · Mod version 1.1.2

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
| **Enchant Absorption** | Grants a five-minute status effect that records only the levels of non-apple enchantments on the apple. It cannot be rolled at a normal enchanting table. |

Eating another absorption apple while the effect is active combines the absorbable enchantments from both apples, keeping the higher level for each. Duration follows vanilla effect rules and does not add up. Hover over Enchant Absorption in the inventory to see the absorbed non-apple enchantments and their levels.

Place an enchanted golden apple that already has Enchant Absorption in the left anvil slot and an enchanted book in the right. Non-apple enchantments from vanilla or other mods can be applied this way; normal conflicts and anvil costs still apply. The same batch limit applies both to the first Enchant Absorption book and to later books: `enchantAbsorptionMaxLevel` defaults to 16 apples (range 1–32). It limits only the number of apples. The independent `enchantAbsorptionLevelCap` sets the maximum level of Enchant Absorption itself (default I, range 1–32), not the levels of absorbed enchantments such as Respiration. For example, a batch limit of 16 and a level cap of 3 allow up to 16 apples per batch and Enchant Absorption up to III.

**Enchanting table:** An enchanted golden apple bearing only Enchant Absorption gets one book-like roll. Once any other enchantment is present, even one added at an anvil, the table no longer offers enchantments for it. Insert them manually or Shift-click up to the anvil batch limit. The three offers roll like ordinary books, including eligible modded enchantments but not extra treasure enchantments. Existing enchantments are kept; duplicates and conflicts are skipped. The entire stack gets the same roll. The cost in XP levels and the number of lapis consumed are each `ceil(vanilla tier cost × apples / configured batch limit)`, rounded once for the stack. With a limit of 16, a third-tier offer costs 1 level and 1 lapis for one apple, 2 of each for eight apples, or 3 of each for sixteen. Bookshelf level requirements are unchanged. Larger stacks do not improve the roll.

**Amplification or Enchant Absorption?** Amplification boosts potion effects. Enchant Absorption affects enchantment levels instead: when the game checks an entity for a non-apple enchantment, it uses the higher of the equipped level and the recorded level. The levels do not add together. This does not enchant your equipment or make apple-specific enchantments work as equipment enchantments.

On the server, each effect tick selects one equipped stack from the slots declared by each enchantment. Both single-level and full-map equipment queries see the higher level; one absorbed level is not applied to every armor piece. Removing the stack or losing the effect disables the bonus. Raw NBT reads, detached copies, and separate accessory systems outside vanilla equipment slots are not covered.

## Which enchantments conflict?

| Incompatible pair | What still works |
| --- | --- |
| Amplification ↔ Infusing | Only the combination is blocked. You can convert an apple with Infusing first, then add Amplification to the result. |
| Enchant Absorption ↔ Infusing | Absorption apples cannot roll Infusing at the enchanting table. You can still convert a regular golden apple with Infusing first, then add Enchant Absorption. |
| Bane of Eden ↔ Bountiful | Bane of Eden can still coexist with Amplification. |

Infusing is the only built-in golden apple enchantment that conflicts with Enchant Absorption. For example, an absorption apple with Glint and Respiration II grants Glint’s usual effects but records only Respiration II.

Mods or packs using custom enchantment categories can mark additional golden apple enchantments with the `apple_enchantment:apple_specific` enchantment tag. It is empty by default; the two built-in apple categories are always recognized.

These restrictions apply in either order. **A curse does not automatically conflict with a beneficial enchantment.**

## Advancements

- **Aura of Gold**: Convert a golden apple with Infusing in your inventory.
- **Overpowered**: Eat a regular or enchanted golden apple with at least three non-curse enchantments. Each enchantment counts once; an additional curse does not prevent the advancement. Enchant Absorption + Respiration + Sharpness is one qualifying combination.

**Mod ID:** `apple_enchantment` · **Author:** SuSen36 · **License:** [GPL-3.0](LICENSE) · [English changelog](changelog_en.txt)
