package fr.ninesliced.shotcave.game.chemistry.consequences;

import fr.ninesliced.shotcave.api.chemistry.ReactionConsequence;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.object.Explosion;
import org.bukkit.configuration.ConfigurationSection;

public class ExplosionConsequence extends ReactionConsequence {
    private final double range;
    private final double damage;
    private final boolean playerFriendly;

    public ExplosionConsequence(ConfigurationSection config) {
        super(config);

        this.range = config.getDouble("range", 5);
        this.damage = config.getDouble("damage", 20);
        this.playerFriendly = config.getBoolean("player-friendly", false);
    }

    @Override
    public void onReact(IGameConfigurableEntity gameEntity) {
        Explosion explosion = new Explosion(gameEntity.getGame(), gameEntity.getEntity().getLocation(), range, damage, playerFriendly);
        explosion.spawn();
    }
}
