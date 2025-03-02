package fr.ninesliced.shotcave.object.weapon.projectile_gun.summoner_gun;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.object.entity.module.actions.LifespanEntityModule;
import fr.ninesliced.shotcave.object.weapon.projectile_gun.ProjectileGun;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class SummonerGun extends ProjectileGun {
    public final IMobConfig mob;
    private final String mobName;
    private double range;

    public SummonerGun(ConfigurationSection section) {
        super(section);
        this.mobName = section.getString("summon-mob", "Zombie");
        this.mob = MobConfigManager.getInstance().getMobConfig(mobName);
        String subCategory = section.getString("sub-category");
        if (subCategory == null) return;

        if (subCategory.equals("projectile")) {
            // FIXME: these are never used ?
            ItemStack projectileSprite = new ItemStack(Material.valueOf(section.getString("projectile", "SNOWBALL").toUpperCase()));
            double projectileSpeed = section.getDouble("projectile-speed", 2);
        } else if (subCategory.equals("raycast")) {
            this.range = section.getDouble("range", 10);
        }

        if (mob == null) {
            LoggerUtil.warning("SummonerGun.<init>: Invalid Mob name " + mobName);
        }
    }

    @Override
    public void initLore() {
        super.initLore();

        itemLore.add(Text.get("weapon.lore.ally.title"), 12); // 4cd
        if (mob == null) {
            itemLore.add(Text.get("weapon.lore.ally.invalid"), 12);
            return;
        }

        int lifespan = 0;
        if (mob.getModules() != null) {
            for (int i = 0; i < mob.getModules().size(); i++) {
                if (mob.getModules().get(i) instanceof LifespanEntityModule) {
                    lifespan = ((LifespanEntityModule) mob.getModules().get(i)).getLifespan();
                    break;
                }
            }
        }

        itemLore.add(Text.format("weapon.lore.ally.damage", this.mob.getDamage()), 12);
        itemLore.add(Text.format("weapon.lore.ally.health", (int) this.mob.getMaxHealth()), 12);
        itemLore.add(Text.format("weapon.lore.ally.lifespan", ((double) lifespan / 20)), 12);
    }

    @Override
    protected Projectile shootProjectile(IGameEntity shooter, Location location, Vector direction, double projectileDamage) {
        Projectile projectileEntity = super.shootProjectile(shooter, location, direction, projectileDamage);

        DataContainer dataContainer = new DataContainer(projectileEntity);
        dataContainer.setString("summon-mob", mobName);

        return projectileEntity;
    }

    public double getRange() {
        return range;
    }

}
