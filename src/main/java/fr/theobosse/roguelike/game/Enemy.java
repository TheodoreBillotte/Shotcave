package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.events.LootCrateEvent;
import fr.theobosse.roguelike.game.loot.LootTableManager;
import fr.theobosse.roguelike.gui.DisplayText;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;

public class Enemy {

    public static ArrayList<Enemy> enemies = new ArrayList<>();

    private final double life;
    private final int damage;
    private final double speed;
    private final String name;
    private final int xp;
    private final String id;
    private final String entityType;
    private final ConfigurationSection section;
    private final Boolean isEnemy;
    private final int mobLifeDuration;
    private final LootTableManager lootInfo;

    public Enemy(ConfigurationSection section) {
        this.section = section;

        this.id = section.getCurrentPath();
        this.life = section.getInt("hp", 10);
        this.damage = section.getInt("damage", 1);
        this.speed = section.getDouble("speed", 1.0);
        this.name = section.getString("name", "Enemy");
        this.xp = section.getInt("xp", 0);
        this.entityType = section.getString("entity-type", "ZOMBIE");
        this.isEnemy = section.getBoolean("is-enemy", true);
        this.mobLifeDuration = section.getInt("mob-life-duration", -1);

        if (section.contains("loot")) {
            this.lootInfo = new LootTableManager(section.getConfigurationSection("loot"));
        } else {
            this.lootInfo = new LootTableManager();
        }
    }

    public static Enemy getEnemy(String id) {
        for (Enemy e : enemies)
            if (e.id.equals(id))
                return e;
        return null;
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("mobs");
        for (String id : config.getKeys(false))
            enemies.add(new Enemy(Objects.requireNonNull(config.getConfigurationSection(id))));
    }

    public Entity spawn(Location loc) {
        EntityType entType = EntityType.valueOf(entityType);
        if (entType == null)
            return null;
        if (loc.getWorld() == null)
            return null;

        Mob mob = (Mob) loc.getWorld().spawnEntity(loc, entType);
        mob.setCustomName(name + " " + (isEnemy ? "§c" : "§a") + "[" + Math.round(life) + "]");

        final int[] mobLifeDurationleft = {mobLifeDuration};

        DataManager dataManager = new DataManager(mob);
        dataManager.set("type", PersistentDataType.STRING, "enemy");
        dataManager.set("id", PersistentDataType.STRING, id);
        dataManager.set("life", PersistentDataType.DOUBLE, life);
        dataManager.set("is-enemy", PersistentDataType.BOOLEAN, isEnemy);

        if (mob.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE) != null)
            mob.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(damage);
        if (mob.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED) != null)
            mob.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(speed * 0.2);
        mob.setNoDamageTicks(0);
        mob.setMaximumNoDamageTicks(0);
        mob.setNoActionTicks(0);

        if (section.contains("equipment.helmet"))
            mob.getEquipment().setHelmet(LootCrateEvent.getItem(section, "equipment.helmet"));
        if (section.contains("equipment.chestplate"))
            mob.getEquipment().setChestplate(LootCrateEvent.getItem(section, "equipment.chestplate"));
        if (section.contains("equipment.leggings"))
            mob.getEquipment().setLeggings(LootCrateEvent.getItem(section, "equipment.leggings"));
        if (section.contains("equipment.boots"))
            mob.getEquipment().setBoots(LootCrateEvent.getItem(section, "equipment.boots"));
        if (section.contains("equipment.main"))
            mob.getEquipment().setItemInMainHand(LootCrateEvent.getItem(section, "equipment.main"));
        if (section.contains("equipment.offhand"))
            mob.getEquipment().setItemInOffHand(LootCrateEvent.getItem(section, "equipment.offhand"));

        if (!isEnemy && mobLifeDuration != -1) {
            DisplayText.spawnFollowingText(mob, new Vector3d(0, .5, 0), "§cREMAINING TIME", (as) -> {
                as.setCustomName(String.format("%03.2f", (float) mobLifeDurationleft[0] / 20));
                mobLifeDurationleft[0]--;
                if (mobLifeDurationleft[0] <= 0) {
                    as.remove();
                    Enemy.die(mob);
                }
                if (mob.getTarget() == null || mob.getTarget().isDead()) {
                    for (Entity entity : mob.getNearbyEntities(10, 10, 10)) {
                        if (entity instanceof LivingEntity && entity != mob && isEntityEnemy(entity)) {
                            mob.setTarget((LivingEntity) entity);
                            break;
                        }
                    }
                }
            });
        }
        return mob;
    }

    public static void die(Entity entity) {
        if (entity instanceof Damageable) {
            ((Damageable) entity).setHealth(0.0);
        } else {
            entity.remove();
        }

        Random rnd = new Random();

        DataManager data = new DataManager(entity);
        Enemy e = data.getEnemy();
        ConfigurationSection section = Configs.getConfig("mobs").getConfigurationSection(e.getId());
        Location loc = entity.getLocation();

        ((ExperienceOrb) entity.getWorld().spawn(loc, EntityType.EXPERIENCE_ORB.getEntityClass())).setExperience(section.getInt("xp"));

        /*
        entity.getWorld().spawnParticle(Particle.SOUL, loc.add(0, 1, 0), 10, 0, 0, 0, 1);
        entity.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, loc.add(0, 1, 0), 10, 0, 0, 0, 1);
        if (section.contains("drop")) {
            for(String item : section.getConfigurationSection("drop").getKeys(false)){
                if (section.contains("drop." + item + ".percent-drop")){
                    int percent_drop = section.getInt("drop." + item + ".percent-drop");
                    if (rnd.nextInt(100) < percent_drop)
                        entity.getWorld().dropItem(loc, LootCrateEvent.getItem(section, "drop." + item));
                } else {
                    entity.getWorld().dropItem(loc, LootCrateEvent.getItem(section, "drop." + item));
                }
            }
        }*/
    }

    public boolean isEntityEnemy(Entity entity) {
        DataManager dataManager = new DataManager(entity);
        return dataManager.contains("is-enemy", PersistentDataType.BOOLEAN) &&
                dataManager.getBoolean("is-enemy");
    }

    public ConfigurationSection getSection() {
        return section;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public double getSpeed() {
        return speed;
    }

    public int getDamage() {
        return damage;
    }

    public int getMobLifeDuration() {
        return mobLifeDuration;
    }

    public double getLife() {
        return life;
    }

    public int getXp() {
        return xp;
    }

    public String getEntityType() {
        return entityType;
    }

}
