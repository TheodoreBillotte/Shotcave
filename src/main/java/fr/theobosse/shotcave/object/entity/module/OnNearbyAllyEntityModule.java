package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameAlly;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.custom.Phase;
import fr.theobosse.shotcave.tool.GameUtil;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnNearbyAllyEntityModule extends GameEntityUpdateModule {
    private Phase phase;
    private int cooldown;
    private double range;

    public OnNearbyAllyEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        List<String> blacklist = List.of("cooldown", "range");

        this.cooldown = section.getInt("cooldown", 0);
        this.range = section.getDouble("range", 0);
        this.phase = new Phase(section, blacklist);
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (cooldown > 0 && gameEntity.getEntity().getTicksLived() % cooldown != 0)
            return;
        System.out.println("test");
        IGameAlly ally = GameUtil.getNearestAttackableAlly(gameEntity.getEntity(), range);
        if (ally == null)
            return;

        phase.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(gameEntity)));
    }
}
