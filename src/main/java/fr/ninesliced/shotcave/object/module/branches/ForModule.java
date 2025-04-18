package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.branches.loops.*;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class ForModule extends GameAction {

    private GameAction loopModule = null;

    public ForModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        String type = section.getString("type", "RANGE");

        switch (type.toUpperCase()) {
            case "RANGE":
                this.loopModule = new ForRangeModule(getSection());
                break;
            case "NEARBY_PLAYERS":
                this.loopModule = new ForNearbyPlayersModule(getSection());
                break;
            case "NEARBY_ENTITIES":
                this.loopModule = new ForNearbyEntitiesModule(getSection());
                break;
            case "NEARBY_ALLIES":
                this.loopModule = new ForNearbyAlliesModule(getSection());
                break;
            case "NEARBY_ENEMIES":
                this.loopModule = new ForNearbyEnemiesModule(getSection());
                break;
            case "ALL_PLAYERS":
                this.loopModule = new ForAllPlayersModule(getSection());
                break;
            case "ALL_ENTITIES":
                this.loopModule = new ForAllEntitiesModule(getSection());
                break;
            case "ALL_ALLIES":
                this.loopModule = new ForAllAlliesModule(getSection());
                break;
            case "ALL_ENEMIES":
                this.loopModule = new ForAllEnemiesModule(getSection());
                break;
            default:
                break;
        }

        if (loopModule == null) {
            LoggerUtil.warning("Invalid loop type: " + type + " !");
            return;
        }

        loopModule.onLoad();
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (loopModule != null) {
            loopModule.action(event, variablesPackage, object);
        }
    }
}
