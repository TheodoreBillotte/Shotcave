package fr.bytebroth.shotcave.game.chemistry.consequences;

import fr.bytebroth.shotcave.api.chemistry.ReactionConsequence;
import fr.bytebroth.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class RemoveEffectsConsequence extends ReactionConsequence {
    private final List<String> effectIds;

    public RemoveEffectsConsequence(ConfigurationSection config) {
        super(config);

        this.effectIds = config.getStringList("effects");
    }

    @Override
    public void onReact(IGameConfigurableEntity gameEntity) {
        if (!(gameEntity instanceof IGameLivingEntity gameLivingEntity)) {
            return;
        }

        for (String effectId: this.effectIds) {
            gameLivingEntity.removeEffect(effectId);
        }
    };
}
