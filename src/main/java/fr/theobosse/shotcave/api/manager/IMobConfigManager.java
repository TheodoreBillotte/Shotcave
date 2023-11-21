package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import org.bukkit.entity.Entity;

import javax.annotation.Nullable;
import java.util.ArrayList;

public interface IMobConfigManager {

    @Nullable IMobConfig getConfigEntity(Entity entity);
    @Nullable IMobConfig getConfigEntity(String id);
    ArrayList<IMobConfig> getMobConfigs();

    IDataContainer getData(Entity entity);

}
