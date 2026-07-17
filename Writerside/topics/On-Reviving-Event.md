# On Reviving Event

Registry key: `on-reviving` &middot; Class: `OnRevivingPlayerModule`

## Description
Intended to fire while a revive is in progress. Runs its nested modules in the player's context and
exposes the reviving ally.

> In the current build this module checks the same completed-revive event as
> [`on-revive`](On-Revive-Event.md), so it effectively runs on a completed revive rather than during the
> revive. Prefer `on-revive` until this is fixed.
> {style="warning"}

## Variables
The reviving ally is exposed under the `ally_` prefix.

## Example
```yaml
on-reviving:
  particle:
    type: HEART
    count: 5
```
