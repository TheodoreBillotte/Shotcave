package fr.ninesliced.shotcave.api.object.entity.module;

import java.util.ArrayList;
import java.util.List;

public abstract class ModuleContainer implements IModuleContainer {
    protected final ArrayList<GameAction> modules = new ArrayList<>();
    protected final ArrayList<UpdateModule> updateModules = new ArrayList<>();

    public void addModule(GameAction module) {
        modules.add(module);

        if (module instanceof UpdateModule updateModule)
            updateModules.add(updateModule);
    }

    public void removeModule(GameAction module) {
        modules.remove(module);

        if (module instanceof UpdateModule updateModule)
            updateModules.remove(updateModule);
    }

    public void loadModules() {
        modules.forEach(GameAction::onLoad);
    }

    public void loadModule(Class<? extends GameAction> clazz) {
        modules.stream()
                .filter(clazz::isInstance)
                .forEach(GameAction::onLoad);
    }

    public boolean hasModule(Class<? extends GameAction> clazz) {
        return modules.stream()
                .anyMatch(clazz::isInstance);
    }

    public <T extends GameAction> List<T> getModules(Class<T> clazz) {
        return modules.stream()
                .map(clazz::cast)
                .toList();
    }

    public <T extends UpdateModule> List<T> getUpdateModules(Class<T> clazz) {
        return updateModules.stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .toList();
    }

    public List<GameAction> getModules() {
        return modules;
    }

    public List<UpdateModule> getUpdateModules() {
        return updateModules;
    }
}
