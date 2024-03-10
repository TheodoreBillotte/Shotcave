# If Module

## Description
The if module is a module that allow you to call submodules if the `condition` is `true`.

Else, you can call submodules if the `condition` is `false`.

## Parameters
- `condition`: The condition to be checked. (it must return a boolean value)
- `then`: The submodules to be called if the `condition` is `true`.
- `else`: The submodules to be called if the `condition` is `false`.

## Example
```yaml
mob:
  on-update:
    cooldown: 5
    if:
      condition: "{entity_health} < 4"
      then:
        broadcast: "I GONNA DIIIIIE !!"
      else:
        broadcast: "I'M FINE :)"
```
