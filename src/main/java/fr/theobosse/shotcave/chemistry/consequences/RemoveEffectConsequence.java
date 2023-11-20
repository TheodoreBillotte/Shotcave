package fr.theobosse.shotcave.chemistry.consequences;

import fr.theobosse.shotcave.api.chemistry.ReactionConsequence;
import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import org.bukkit.configuration.ConfigurationSection;

public class RemoveEffectConsequence extends ReactionConsequence {
    private final String effectId;

    public RemoveEffectConsequence(ConfigurationSection config) {
        super(config);

        this.effectId = config.getString("remove");
    }

    @Override
    public void onReact(IGameEntity gameEntity) {
        if (!(gameEntity instanceof IGameLivingEntity gameLivingEntity)) {
            return;
        }

        gameLivingEntity.removeEffect(this.effectId);
    };
}
