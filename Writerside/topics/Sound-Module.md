# Sound Action

Registry key: `sound` &middot; Class: `SoundModule`

## Description
Plays a sound at the event location.

## Parameters
`sound` (Sound, default `ENTITY_CAT_DEATH`)
: The Bukkit sound to play. A custom/namespaced sound string also works.

`category` (SoundCategory, default *none*)
: The sound category. Optional.

`volume` (Float, default `1`)
: Playback volume.

`pitch` (Float, default `1`)
: Playback pitch.

## Example
```yaml
on-death:
  sound:
    sound: ENTITY_GENERIC_EXPLODE
    volume: 1.0
    pitch: 0.8
```
