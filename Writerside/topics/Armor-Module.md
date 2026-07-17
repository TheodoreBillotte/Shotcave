# Armor Module

[Armor](Armors.md) pieces and [armor sets](Armors.md#armor-sets) can carry `modules` that react to
what happens to the **wearer** while the armor is equipped (or, for a set, while the required number of
pieces is worn).

The module language — events, [branches](Branches.md) and [actions](Actions.md) — is the same one used
by [entities](Entity-Module.md). The events fire against the wearing player.

## Where modules go

Armor modules live under a piece or an armor-set step:

```yaml
# armor-sets.yml
IceRevenge:
  4:
    luck: 100
  modules:
    on-damaged:
      random:
        probability: "{armor_set_sum_luck}"
        modules:
          external-call:
            id: '{damager_uuid}'
            modules:
              add-custom-effect:
                frost: 200
```

Because armor modules run in the wearer's context, they use the same **player/entity events** as
entities: `on-damaged`, `on-damage`, `on-update`, `on-kill`, `on-revive`, and so on. See
[Entity Modules](Entity-Module.md#events) for the full list.

## Reading armor stats

Armor modules can read the wearer's armor stats through `armor_*` variables (for a single piece) and
`armor_set_*` variables (for a set), such as:

- `armor_luck`, `armor_defense`, `armor_bullet_damage`, `armor_cooldown_reduction`…
- `armor_set_sum_luck` — the summed `luck` of every worn piece in the set.

Any key under the armor or set's `properties` is also available as `{key}`.

## Property priority

When the same stat or property is defined in more than one place, the value with the highest priority
wins:

1. The individual **armor piece**
2. The active **set step** (1–4)
3. The **set default** (top level)

> See [Armors](Armors.md) for the stat fields and set structure, and [Variables](Variables.md) for the
> complete `armor_*` and `armor_set_*` lists.
> {style="note"}
