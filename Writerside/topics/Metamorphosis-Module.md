# Metamorphosis Action

Registry key: `metamorphosis` &middot; Class: `MetamorphosisEntityModule`

## Description
Removes the current living entity and replaces it with another mob at the same location — but only if
the replacement has enough space to spawn. Boss status is inherited from the original.

## Parameters
`mob-id` (Entity ID)
: The replacement [entity](Entities.md).

`on-ground` (Boolean, default `false`)
: When `true`, the replacement snaps to the lowest solid block.

`is-important` (Boolean, default `false`)
: Whether the replacement counts toward the level's kill goal.

## Example
```yaml
on-damaged:
  if:
    condition: "{entity_health} < 5"
    then:
      metamorphosis:
        mob-id: EnragedForm
        on-ground: true
```
