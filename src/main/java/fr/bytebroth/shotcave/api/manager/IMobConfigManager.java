package fr.bytebroth.shotcave.api.manager;

import fr.bytebroth.shotcave.api.object.IDataContainer;
import fr.bytebroth.shotcave.api.object.entity.IMobConfig;
import org.bukkit.entity.Entity;

import javax.annotation.Nullable;
import java.util.ArrayList;

public interface IMobConfigManager {

    @Nullable IMobConfig getConfigEntity(Entity entity);
    @Nullable IMobConfig getConfigEntity(String id);
    ArrayList<IMobConfig> getMobConfigs();

    IDataContainer getData(Entity entity);

}
