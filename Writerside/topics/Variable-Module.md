# Variable Action

Registry key: `var` &middot; Class: `VariableModule`

## Description
Creates or updates a [variable](Variables.md). If a visible variable with the given `name` already
exists, its value is updated through its setter (read-only dynamic variables silently ignore the
write). Otherwise a new local variable is created on the current object.

## Parameters
`name` (String, default *none*)
: The variable name. If `null`, the action does nothing.

`value` (String, default *none*)
: The new value. If `null`, the action does nothing.

## Example
```yaml
on-spawn:
  var:
    name: "exploded"
    value: "false"
```

> `value` is evaluated as an [expression](Variables.md), so quote string literals (`'"angry"'`) and
> feel free to compute (`"{event_damage} + {damage}"`).
> {style="note"}
