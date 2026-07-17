# Equipment Action

Registry key: `equipment` &middot; Class: `EquipmentEntityModule`

## Description
Equips the current living entity. Each slot is a [loot entry](Loot-Tables.md#entry-types), so it can be
a plain item, a [weapon](Weapons.md) or an [armor](Armors.md) piece (including custom-textured heads).

## Parameters
Each of the following is an optional loot-entry section:

`helmet`, `chestplate`, `leggings`, `boots`
: The four armor slots.

`main`
: The main-hand item.

`offhand`
: The off-hand item.

## Example
```yaml
on-spawn:
  equipment:
    main:
      type: ITEM
      material: STONE_PICKAXE
    offhand:
      type: ITEM
      material: TORCH
    helmet:
      type: ARMOR
      armor-type: ZombieMinerHead
    chestplate:
      type: ARMOR
      armor-type: MinerChestplate
```
