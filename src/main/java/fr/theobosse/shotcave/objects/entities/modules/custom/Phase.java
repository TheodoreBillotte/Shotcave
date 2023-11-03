package fr.theobosse.shotcave.objects.entities.modules.custom;

import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;

import java.util.ArrayList;
import java.util.List;

public class Phase {

    private final List<GameEntityModule> modules = new ArrayList<>();
    private final List<GameEntityUpdateModule> updateModules = new ArrayList<>();


    public void addModule(GameEntityModule module) {
        modules.add(module);

        if (module instanceof GameEntityUpdateModule) {
            updateModules.add((GameEntityUpdateModule) module);
        }
    }

    public List<GameEntityModule> getModules() {
        return modules;
    }

    public List<GameEntityUpdateModule> getUpdateModules() {
        return updateModules;
    }
}
