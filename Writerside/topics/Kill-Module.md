# Kill Action

Registry key: `kill` &middot; Class: `KillEntityModule`

## Description
Kills the event's living entity. Two forms are supported:

- **Scalar form** (`kill: <uuid>`) — sets the killer to that entity and the cause to `CUSTOM`.
- **Structured form** — reads `killer` and `cause`.

## Parameters
`kill` (Entity UUID)
: Scalar shorthand. The killer entity; cause defaults to `CUSTOM`.

`killer` (Entity UUID, default *none*)
: Structured form: the entity credited with the kill.

`cause` (DamageReason, default `UNKNOWN`)
: Structured form: the death cause.

## Example
```yaml
on-damaged:
  kill: "{damager_uuid}"
```

> The resolved killer is treated as a player internally; supplying a non-player UUID may fail.
> {style="warning"}
