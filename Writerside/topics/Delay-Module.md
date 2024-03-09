# Delay Module

## Description
The delay module is a module that allow you to call submodules after a certain amount of time.

## Parameters
- `delay`: The delay before the submodules are called. (in ticks)

## Exemple
The following example will broadcast "Hello :)" after 5 seconds.
```yaml
mob:
  on-spawn:
    delay:
      delay: 20 * 5 # 20 ticks = 1 second
      broadcast: "Hello :)"
```
