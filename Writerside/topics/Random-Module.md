# Random Module

## Description
The random module is a module that allow you to call submodules if the `probability` is greater than a random number.

## Parameters
`probability`: The probability of the random module to be called. (from 0 to 1)

## Exemple
The following example will broadcast "Hello :)" with a 50% chance.
```yaml
mob:
  on-spawn:
    random:
      probability: 0.5
      broadcast: "Hello :)"
```