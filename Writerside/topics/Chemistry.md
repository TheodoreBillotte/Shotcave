# Chemistry (Elements, Effects &amp; Reactions)

The chemistry system powers Shotcave's **status effects and synergies** — freezing, burning, petrol,
poison, and the explosive combos that reward coordinated teams. It is configured by three files in
`plugins/Shotcave/chemistry/`.

<deflist>
<def title="elements.yml">
The list of raw <b>elements</b> that exist in the game.
</def>
<def title="effects.yml">
<b>Custom effects</b> — timed status effects made of one or more elements, with their own
<a href="Actions.md">module</a> behavior while active.
</def>
<def title="reactions.yml">
<b>Reactions</b> — what happens when two elements meet on the same target.
</def>
</deflist>

## Elements

`elements.yml` is a flat list of element names. They are referenced by [weapons](Weapons.md),
[entities](Entities.md) and effects.

```yaml
elements:
  - ice
  - fire
  - petroleum
  - tnt
  - poison
  - electricity
  - heavy
```

## Effects

Each entry in `effects.yml` is a custom effect keyed by name.

```yaml
frost:
  elements: [ice]
  interval: 10
  block: ICE
  modules:
    on-tick:
      damage: 1
      add-potion-effect:
        SLOWNESS:
          duration: 12
          amplifier: 2
    on-update:
      cooldown: 5
      modules:
        particle:
          type: SNOWFLAKE
          count: 7
```

`elements` (List of String)
: The elements this effect carries. These are what react with other elements.

`interval` (Integer, ticks)
: How often the effect "ticks" (`on-tick` fires).

`block` (Material, optional)
: A visual block associated with the effect.

`modules` (Section)
: Behavior hooks: [`on-apply`](On-Apply-Event.md) (when applied), [`on-tick`](On-Tick-Event.md) (every
`interval`), `on-update` (per-tick polling, like entity [`on-update`](On-Update-Event.md)), and
[`on-remove`](On-Remove-Event.md) (when it ends). See [Effect &amp; Reaction Events](Effect-Events.md).

Effects are applied to entities with the [`add-custom-effect`](Add-Custom-Effect-Module.md) action, or
by weapons/bullets carrying `effects`.

## Reactions

Each entry in `reactions.yml` defines what happens when a **base** element meets a **reactant**
element on the same entity.

```yaml
explosive-petroleum:
  reactants:
    - base: tnt
      reactant: fire
      reciprocal: true
    - base: petroleum
      reactant: fire
      reciprocal: true
  modules:
    explosion:
      range: 5
      damage: 20
      player-friendly: true
      source: "{source_uuid}"
    remove-custom-effect:
      - petroleum-soak
      - burn
```

`reactants` (Section or List)
: One or more `{ base, reactant, reciprocal }` triples. When an entity carrying `base` is hit by
`reactant` (or vice-versa if `reciprocal: true`), the reaction fires.

`reciprocal` (Boolean)
: When `true`, the pairing works in both directions.

`modules` (Section)
: The [actions](Actions.md) run when the reaction triggers (optionally wrapped in
[`on-trigger`](On-Trigger-Event.md)). Reaction modules can read `reaction_element_base`,
`reaction_element_reactant`, and the `entity_*` / `source_*` [variables](Variables.md).

### Example: ice + heavy

```yaml
ice-break:
  reactants:
    base: ice
    reactant: heavy
    reciprocal: false
  modules:
    damage: 15
    remove-custom-effect:
      - frost
```

A frozen (`ice`) target struck by a `heavy` hit shatters for bonus damage and loses its frost effect.

> This is the mechanism behind the "cover an enemy in petrol, then ignite it" synergy described in the
> [overview](Overall.md).
> {style="note"}
