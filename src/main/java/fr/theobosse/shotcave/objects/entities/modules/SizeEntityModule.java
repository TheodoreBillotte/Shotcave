package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.MagmaCube;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Slime;

public class SizeEntityModule extends GameEntityUpdateModule {

    private final int size;

    public SizeEntityModule(ConfigurationSection section) {
        super(section);

        this.size = section.getInt("size", 1);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        Entity entity = event.getGameEntity().getEntity();
        if (entity instanceof Slime slime)
            slime.setSize(size);
        if (entity instanceof MagmaCube magmaCube)
            magmaCube.setSize(size);
        if (entity instanceof Phantom phantom)
            phantom.setSize(size);
    }
}
