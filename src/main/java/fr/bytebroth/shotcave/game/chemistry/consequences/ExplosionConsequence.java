package fr.bytebroth.shotcave.game.chemistry.consequences;

import fr.bytebroth.shotcave.api.chemistry.ReactionConsequence;
import fr.bytebroth.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.bytebroth.shotcave.object.Explosion;
import org.bukkit.configuration.ConfigurationSection;

public class ExplosionConsequence extends ReactionConsequence {
    private final double range;
    private final double damage;
    private final boolean isPlayerFriendly;

    public ExplosionConsequence(ConfigurationSection config) {
        super(config);

        this.range = config.getDouble("range", 5);
        this.damage = config.getDouble("damage", 20);
        this.isPlayerFriendly = config.getBoolean("player-friendly", false);
    }

    @Override
    public void onReact(IGameConfigurableEntity gameEntity) {
        Explosion explosion = new Explosion(gameEntity.getGame(), gameEntity.getEntity().getLocation(), range, damage, !isPlayerFriendly);
        explosion.spawn();
    };
}
