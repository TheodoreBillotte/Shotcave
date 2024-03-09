# Time Phase Module

## Description
The time phase module is a module that allow you to call submodules if the mob `lifetime` is in a certain phase.

## Parameters
- `phase-delay`: The delay before the first phase. (in ticks)
- `phase-name`: The name of the phase. (it can be anything)
  - `cooldown`: The delay before the next phase. (in ticks)

## Exemple
The following example will broadcast "Hello :)" if the mob lifetime is between 0 and 10 seconds.
And will broadcast "Goodbye :)" if the mob lifetime is between 10 and 15 seconds.

> This loop is infinite while the module can be called
> {style="note"}
```yaml
mob:
  on-spawn:
    time-phases:
      phase-delay: 10 * 20 # 10 seconds = 200 ticks
      0-10: # This is the name of the phase (it can be anything)
        broadcast: "Hello :)"
      10-15:
        # if you want a different cooldown for this phase, you can add a `cooldown` key
        cooldown: 5 * 20 # 10 seconds = 200 ticks
        broadcast: "Goodbye :)"
```
