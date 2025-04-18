package fr.ninesliced.shotcave.api.object.module;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.variables.VariablesPackage;

import java.util.ArrayList;
import java.util.List;

public abstract class ModuleContainer implements IModuleContainer {
    protected final ArrayList<IGameAction> modules = new ArrayList<>();
    protected final ArrayList<IUpdateModule> updateModules = new ArrayList<>();

    public void addModule(IGameAction module) {
        modules.add(module);

        if (module instanceof IUpdateModule updateModule)
            updateModules.add(updateModule);
    }

    public void removeModule(GameAction module) {
        modules.remove(module);

        if (module instanceof IUpdateModule updateModule)
            updateModules.remove(updateModule);
    }

    public void loadModules() {
        modules.forEach(IGameAction::onLoad);
    }

    public void loadModule(Class<? extends IGameAction> clazz) {
        modules.stream()
                .filter(clazz::isInstance)
                .forEach(IGameAction::onLoad);
    }

    public boolean hasModule(Class<? extends IGameAction> clazz) {
        return modules.stream()
                .anyMatch(clazz::isInstance);
    }

    public <T extends IGameAction> List<T> getModules(Class<T> clazz) {
        return modules.stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .toList();
    }

    public <T extends IUpdateModule> List<T> getUpdateModules(Class<T> clazz) {
        return updateModules.stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .toList();
    }

    public void actions(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        modules.forEach(m -> m.action(event, variablesPackage, object));
    }

    public List<IGameAction> getModules() {
        return modules;
    }

    public List<IUpdateModule> getUpdateModules() {
        return updateModules;
    }
}
