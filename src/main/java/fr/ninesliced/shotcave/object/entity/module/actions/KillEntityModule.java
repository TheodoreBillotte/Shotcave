package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DamageReasonResult;
import fr.ninesliced.shotcave.variables.types.StringResult;

import java.util.UUID;

public class KillEntityModule extends GameEntityModule {
    private StringResult killer;
    private DamageReasonResult cause;

    public KillEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        if (section.contains("kill")) {
            this.killer = section.getString("kill", null);
            this.cause = section.getDamageReason("cause-does-not-exist", DamageReason.CUSTOM);
        } else {
            this.killer = section.getString("killer", null);
            this.cause = section.getDamageReason("cause", DamageReason.UNKNOWN);
        }
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity living))
            return;

        IGamePlayer killer = null;
        String killerId = this.killer.get(variablesPackage);
        try {
            UUID uuid = UUID.fromString(killerId);
            killer = event.getGame().getGamePlayer(uuid);
        } catch (Exception ignored) {}

        living.kill(killer, cause.get(variablesPackage));
    }
}
