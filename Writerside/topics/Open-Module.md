# Open Action

Registry key: `open` &middot; Class: `OpenLootCrateModule`

## Description
Opens the current [loot crate](Loot-Crates.md) with the cause `OPEN`. Only has an effect when the module
is attached to a loot crate object.

## Parameters
`open` (Entity UUID, default *none*)
: The entity credited as the opener.

## Example
```yaml
# lootcrates.yml
on-damaged:
  open: "{damager_uuid}"
```
