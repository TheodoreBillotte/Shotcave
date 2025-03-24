package fr.ninesliced.shotcave.object.entity.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.branches.loops.*;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class ForEntityModule extends GameEntityModule {

    private GameEntityModule loopModule = null;

    public ForEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        String type = section.getString("type", "RANGE");

        switch (type.toUpperCase()) {
            case "RANGE":
                this.loopModule = new ForRangeEntityModule(getSection());
                break;
            case "NEARBY_PLAYERS":
                this.loopModule = new ForNearbyPlayersEntityModule(getSection());
                break;
            case "NEARBY_ENTITIES":
                this.loopModule = new ForNearbyEntitiesEntityModule(getSection());
                break;
            case "NEARBY_ALLIES":
                this.loopModule = new ForNearbyAlliesEntityModule(getSection());
                break;
            case "NEARBY_ENEMIES":
                this.loopModule = new ForNearbyEnemiesEntityModule(getSection());
                break;
            case "ALL_PLAYERS":
                this.loopModule = new ForAllPlayersEntityModule(getSection());
                break;
            case "ALL_ENTITIES":
                this.loopModule = new ForAllEntitiesEntityModule(getSection());
                break;
            case "ALL_ALLIES":
                this.loopModule = new ForAllAlliesEntityModule(getSection());
                break;
            case "ALL_ENEMIES":
                this.loopModule = new ForAllEnemiesEntityModule(getSection());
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
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (loopModule != null) {
            loopModule.action(event, variablesPackage);
        }
    }
}
