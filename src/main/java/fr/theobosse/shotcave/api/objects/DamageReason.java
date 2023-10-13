package fr.theobosse.shotcave.api.objects;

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
    EXPLOSION,
    NATURAL,
    FROST,
    NONPLAYER,
    PROJECTILE,
    UNKNOWN
}


