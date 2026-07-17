# Random Module

## Description
The `random` module executes its nested modules with a given **probability**.

A random number from `0` to `100` is rolled; the nested modules run when `probability` is greater than
or equal to that number. So `probability: 100` always runs, and `probability: 0` effectively never
runs.

## Parameters
`probability` (0–100)
: The percent chance the nested modules run. Defaults to `0`.

`modules`
: The modules to execute when the roll succeeds.

## Example
The following example broadcasts "Hello :)" with a 50% chance.
```yaml
mob:
  on-spawn:
    random:
      probability: 50
      modules:
        broadcast: "Hello :)"
```

> `probability` accepts a [variable](Variables.md), which is how armor sets scale an effect by
> `{armor_set_sum_luck}`.
> {style="note"}
