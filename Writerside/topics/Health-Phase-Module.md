# Health Phase Module

## Description
The health phase module is a module that allow you to call submodules if the mob `health` is in a certain phase percentage.

## Parameters
- `phases`: The phases of the health. (from 0 to 100)

## Example
The following example will broadcast "I'M FINE" if the mob health is between 100 and 20%.
But will broadcast "I GONNA DIIIIIE" if the mob health is between 20 and 0%.
```yaml
mob:
  on-update:
    health-phases:
      100:
        broadcast: "I'M FINE"
      20:
        broadcast: "I GONNA DIIIIIE"
```
