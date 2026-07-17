# Broadcast Action

Registry key: `broadcast` &middot; Class: `BroadcastModule`

## Description
Broadcasts a message to every player in the current game.

## Parameters
`broadcast` (String, default `Hello world!`)
: The message to broadcast. Accepts [variables](Variables.md).

## Example
```yaml
on-damaged:
  broadcast: "{entity_name} took a hit!"
```

Scalar shorthand is the normal form:

```yaml
broadcast: "Hello :)"
```
