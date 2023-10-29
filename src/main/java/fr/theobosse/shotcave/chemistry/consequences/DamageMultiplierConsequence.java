package fr.theobosse.shotcave.chemistry.consequences;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.chemistry.ReactionConsequence;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import org.bukkit.configuration.ConfigurationSection;

public class DamageMultiplierConsequence extends ReactionConsequence {
    private final double damageMultiplier;

    public DamageMultiplierConsequence(ConfigurationSection config) {
        super(config);

        this.damageMultiplier = config.getDouble("multiplier");
    }

    @Override
    public void onReact(IGameEntity gameEntity) {
        if (!(gameEntity instanceof GameLivingEntity gameLivingEntity)) {
            return;
        }


    };
}
