package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrateConfig;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

public interface ILootCrateManager {
    void load();
    @Nullable
    ILootCrateConfig getLootCrateConfig(String id);
    ArrayList<ILootCrateConfig> getLootCrateConfigs();
}
