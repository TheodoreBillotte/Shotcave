# Weapon Module

Weapons express their custom behavior mainly through their [bullet](Bullets.md). A bullet carries a
`modules` block driven by **bullet events**, giving you full control over what a shot does as it is
fired, travels, and lands.

The module language — events, [branches](Branches.md) and [actions](Actions.md) — is the same one used
by [entities](Entity-Module.md). This page documents the events available in the weapon/bullet context.

> Modules placed directly on a [weapon](Weapons.md) are parsed but currently have no runtime effect;
> attach behavior to the weapon's [bullet](Bullets.md) instead.
> {style="warning"}

## Where modules go

```yaml
# bullets.yml
summoner:
  properties:
    mob: "Dummy"
  modules:
    on-hit:
      spawn:
        mob-id: "{mob}"
        amount: 1
```

## Bullet events

Each event has its own page with variables and examples:

[**on-shoot**](On-Shoot-Event.md)
: When the bullet is created and fired.

[**on-travel**](On-Travel-Event.md)
: Every `distance` blocks travelled (takes a `distance` parameter and nested `modules:`).

[**on-hit**](On-Hit-Event.md)
: When the bullet hits anything (entity or block).

[**on-hit-entity**](On-Hit-Entity-Event.md)
: When the bullet hits an entity (adds `victim_*`).

[**on-hit-block**](On-Hit-Block-Event.md)
: When the bullet hits a block (adds `block_*`).

[**on-expire**](On-Expire-Event.md)
: When the bullet reaches the end of its range.

## Variables

Inside these events you can read bullet variables such as `bullet_damage`, `bullet_loc_x/y/z`,
`bullet_dir_x/y/z` and `bullet_distance`, the firing weapon's stats, and the `shooter_*` context. Any
key under the bullet or weapon's `properties` is also available as `{key}`.

> See [Variables](Variables.md) for the complete bullet and weapon variable lists, and
> [Bullets](Bullets.md) for worked examples like the ricochet and rainbow bullets.
> {style="note"}
