# On Revive Event

Registry key: `on-revive` &middot; Class: `OnRevivePlayerModule`

## Description
Triggered when a fainted player is revived by an ally. Runs its nested modules in the player's context.

## Variables
The reviving ally is exposed under the `ally_` prefix (see [Variables](Variables.md#prefixed-variables)):
`ally_name`, `ally_uuid`, `ally_type`, and so on.

## Example
```yaml
on-revive:
  broadcast: "{player_name} was revived by {ally_name}!"
```

> During automatic revives the ally may be null, which can cause errors when reading `ally_*`.
> {style="warning"}
