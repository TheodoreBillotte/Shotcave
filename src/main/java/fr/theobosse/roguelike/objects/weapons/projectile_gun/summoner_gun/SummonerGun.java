package fr.theobosse.roguelike.objects.weapons.projectile_gun.summoner_gun;

import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.projectile_gun.ProjectileGun;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class SummonerGun extends ProjectileGun {
    public final Enemy mob;
    private final String subCategory;
    private final String mobName;
    private double range;
    private ItemStack projectileSprite;
    private double projectileSpeed;

    public SummonerGun(ConfigurationSection section) {
        super(section);
        this.mobName = section.getString("summon-mob", "Zombie");
        this.mob = Enemy.getEnemy(mobName);
        this.subCategory = section.getString("sub-category");
        if (subCategory == null) return;

        if (subCategory.equals("projectile")) {
            this.projectileSprite = new ItemStack(Material.valueOf(section.getString("projectile", "SNOWBALL")));
            this.projectileSpeed = section.getDouble("projectile-speed", 2);

        } else if (subCategory.equals("raycast")) {
            this.range = section.getDouble("range", 10);
        }

        if (mob == null) {
            DebugUtil.warning("SummonerGun.<init>: Invalid Mob name " + mobName);
        }
    }

    @Override
    public void initLore() {
        super.initLore();

        itemLore.add(Text.get("weapon.lore.ally.title"), 12); // 4cd
        itemLore.add(Text.format("weapon.lore.ally.damage", this.mob.getDamage()), 12);
        itemLore.add(Text.format("weapon.lore.ally.health", (int) this.mob.getLife()), 12);
        itemLore.add(Text.format("weapon.lore.ally.lifespan", ((double) this.mob.getLifespan() / 20)), 12);
    }

    @Override
    protected Projectile shootProjectile(LivingEntity shooter, Vector direction, Material projectileMaterial, double projectileDamage) {
        Projectile projectileEntity = super.shootProjectile(shooter, direction, projectileMaterial, projectileDamage);

        DataManager dataManager = new DataManager(projectileEntity);
        dataManager.setString("summon-mob", mobName);

        return projectileEntity;
    }

    public double getRange() {
        return range;
    }

}
