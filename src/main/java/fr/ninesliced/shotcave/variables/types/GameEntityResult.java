package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class GameEntityResult {
    private final StringResult rawValue;
    private final IGameEntity defaultValue;

    public GameEntityResult(ConfigurationSection section, String key, IGameEntity defaultValue) {
        this.rawValue = new StringResult(section, key, null);
        this.defaultValue = defaultValue;
    }

    @Nullable
    public IGameEntity get(IGame game, VariablesPackage variablesPackage) {
        String rawId = this.rawValue.get(variablesPackage);

        if (rawId == null || rawId.isEmpty())
            return defaultValue;

        UUID uuid;
        try {
            uuid = UUID.fromString(rawId);
        } catch (IllegalArgumentException e) {
            LoggerUtil.warning("Invalid entity id '" + rawId + "' !");
            return defaultValue;
        }

        IGameEntity entity = game.getEntity(uuid);
        if (entity == null)
            entity = game.getGamePlayer(uuid);
        return entity != null ? entity : defaultValue;
    }
}
