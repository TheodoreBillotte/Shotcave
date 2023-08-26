package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.Debug;

import java.util.ArrayList;
import java.util.UUID;

public class MushroomGuy extends RunnableEnemy {
    private int SPAWN_TIMER = 10;
    private String enemyToSpawnId = "MushroomSpore";

    public MushroomGuy(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner) {
        Entity entity = super.spawn(loc, game, isBoss, summoner);

        DataManager data = new DataManager(entity);
        data.setString("spore-id", "");

        return entity;
    }

    @Override
    public void run(int deltaTimeTicks, Entity entity) {
        DataManager data = new DataManager(entity);
        Enemy sporeEnemy = Enemy.getEnemy(enemyToSpawnId);

        if (sporeEnemy == null) {
            DebugUtil.warning("MushroomGuy.run: enemy to spawn cannot be found");
            return;
        }

        String sporeId = data.getString("spore-id");
        if (sporeId.equals("")) {
            return;
        }

        Entity spore;
        try {
            spore = Bukkit.getEntity(UUID.fromString(sporeId));
        } catch (Exception e) {
            return;
        }

        if (spore == null) {
            Entity newSpore = sporeEnemy.spawn(entity.getLocation());
            data.setString("spore-id", newSpore.getUniqueId().toString());
        }
    }
}
