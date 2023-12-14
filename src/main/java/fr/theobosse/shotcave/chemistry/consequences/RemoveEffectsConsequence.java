package fr.theobosse.shotcave.chemistry.consequences;

import fr.theobosse.shotcave.api.chemistry.GameEffect;
import fr.theobosse.shotcave.api.chemistry.ReactionConsequence;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class RemoveEffectsConsequence extends ReactionConsequence {
    private final List<String> effectIds;

    public RemoveEffectsConsequence(ConfigurationSection config) {
        super(config);

        this.effectIds = config.getStringList("effects");
    }

    @Override
    public void onReact(IGameEntity gameEntity) {
        if (!(gameEntity instanceof IGameLivingEntity gameLivingEntity)) {
            return;
        }

        for (String effectId: this.effectIds) {
            gameLivingEntity.removeEffect(effectId);
        }
    };
}
