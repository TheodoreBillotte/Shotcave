package fr.theobosse.shotcave.objects.weapons.projectile_gun.summoner_gun;

import fr.theobosse.shotcave.api.manager.DataContainer;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.entities.modules.LifespanEntityModule;
import fr.theobosse.shotcave.objects.weapons.projectile_gun.ProjectileGun;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class SummonerGun extends ProjectileGun {
    public final MobConfig mob;
    private final String mobName;
    private double range;

    public SummonerGun(ConfigurationSection section) {
        super(section);
        this.mobName = section.getString("summon-mob", "Zombie");
        this.mob = MobConfigManager.getConfigEntity(mobName);
        String subCategory = section.getString("sub-category");
        if (subCategory == null) return;

        if (subCategory.equals("projectile")) {
            ItemStack projectileSprite = new ItemStack(Material.valueOf(section.getString("projectile", "SNOWBALL")));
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
    protected Projectile shootProjectile(LivingEntity shooter, Vector direction, Material projectileMaterial, double projectileDamage) {
        Projectile projectileEntity = super.shootProjectile(shooter, direction, projectileMaterial, projectileDamage);

        DataContainer dataContainer = new DataContainer(projectileEntity);
        dataContainer.setString("summon-mob", mobName);

        return projectileEntity;
    }

    public double getRange() {
        return range;
    }

}
