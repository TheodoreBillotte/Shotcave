# Loot Crate Events

**Loot crate events** are module hooks attached to a [loot crate](Loot-Crates.md) in `lootcrates.yml`.
They run in the crate's context.

[**on-open**](On-Lootcrate-Open-Event.md)
: When the crate is opened. Exposes the opener and lets you cancel the opening or its loot.

[**on-damaged**](On-Damaged-Event.md)
: When the crate takes damage. (Shared with the entity damaged event; in a crate context it exposes the
crate's damage variables.)

> For the player-side crate event, see [On Open Crate](On-Open-Crate-Event.md) under
> [Player Events](Player-Events.md).
> {style="note"}
