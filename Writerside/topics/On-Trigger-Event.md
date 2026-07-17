# On Trigger Event

Registry key: `on-trigger` &middot; Class: `OnReactionTriggerModule`

## Description
Triggered when a [chemistry reaction](Chemistry.md) fires (two elements meet on an entity). Runs its
nested modules in the reaction's context. Used inside `chemistry/reactions.yml`.

## Variables
| Variable | Description |
|----------|-------------|
| `reaction_element_base` | The base element of the reaction. |
| `reaction_element_reactant` | The reactant element. |
| `entity_*` | The affected entity. |
| `source_*` | The source of the reaction. |

## Example
```yaml
# chemistry/reactions.yml
explosive-petroleum:
  reactants:
    - base: petroleum
      reactant: fire
      reciprocal: true
  modules:
    on-trigger:
      explosion:
        range: 5
        damage: 20
        source: "{source_uuid}"
```

> Reaction modules are often written directly (without an `on-trigger` wrapper) as in the bundled
> `reactions.yml`; both forms run when the reaction fires.
> {style="note"}
