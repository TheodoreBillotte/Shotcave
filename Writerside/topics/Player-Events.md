# Player Events

**Player events** are module hooks that fire in response to what a player does during a game. They run
in the player's context and are used inside [entity modules](Entity-Module.md) (and anywhere the
player is the modular object).

[**on-buy**](On-Buy-Event.md)
: When a player buys an item from a shop.

[**on-drop**](On-Drop-Event.md)
: When a player drops an item.

[**on-pickup**](On-Pickup-Event.md)
: When a player picks up a collectible.

[**on-faint**](On-Faint-Event.md)
: When a player faints.

[**on-revive**](On-Revive-Event.md)
: When a fainted player is revived.

[**on-reviving**](On-Reviving-Event.md)
: While a revive is in progress.

[**on-kill**](On-Kill-Event.md)
: When a player kills a living entity.

[**on-open-door**](On-Open-Door-Event.md)
: When a player opens a door.

[**on-open-crate**](On-Open-Crate-Event.md)
: When a player opens a loot crate.

[**on-shoot**](On-Shoot-Player-Event.md)
: When a player shoots (note: shadowed by the bullet `on-shoot` key).
