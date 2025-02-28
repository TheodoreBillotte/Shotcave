package fr.ninesliced.shotcave.api.event.enums;

public enum DamageReason {
    MELEE,
    /**
     * Melee damage from a non-melee type weapon
     */
    MELEE_WEAK,
    /**
     * Damage from a raycast gun
     */
    RAYCAST,
    FIRE,
    EXPLOSION,
    NATURAL,
    FROST,
    ENTITY_MELEE,
    PROJECTILE,
    POISON,
    /**
     * Death when the entity's passenger dies.
     */
    PASSENGER_DEATH,
    MODULE,
    THORNS,
    CUSTOM, UNKNOWN
}


