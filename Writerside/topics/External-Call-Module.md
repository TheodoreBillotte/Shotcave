# External Call Branch

Registry key: `external-call` &middot; Class: `ExternalCallEntityModule`

## Description
Runs a set of nested modules against **another** entity, chosen by UUID. This is how you act on someone
other than the module's owner — for example the entity that damaged you, or a `target_*` from a
[`for`](For-Module.md) loop.

The target must resolve to a configurable entity; otherwise nothing happens.

## Parameters
`id` (Entity UUID, default *none*)
: The UUID of the entity to run the nested modules on.

`modules` (Section)
: The modules executed in the target's context.

## Example
```yaml
on-damaged:
  external-call:
    id: '"{damager_uuid}"'
    modules:
      damage: 2
      add-custom-effect:
        frost: 200
```

> Nested placeholders still resolve against the caller's variables unless they are loop locals.
> Pass values explicitly (as with `{damager_uuid}` above) when in doubt.
> {style="note"}
