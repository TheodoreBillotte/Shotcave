package fr.theobosse.shotcave.objects.weapons.projectile_gun.summoner_gun;

import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.objects.entities.modules.DynamiteEntityModule;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.configuration.ConfigurationSection;

public class DynamiteWeapon extends SummonerGun {
    public DynamiteWeapon(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void initLore() {
        super.initLore();

        DynamiteEntityModule dyn = null;
        for (GameEntityModule module : mob.getModules()) {
            if (module instanceof DynamiteEntityModule) {
                dyn = (DynamiteEntityModule) module;
                break;
            }
        }

        if (dyn == null) {
            LoggerUtil.warning("DynamiteWeapon.initLore: cannot find DynamiteEntityModule");
            return;
        }

        itemLore.clearBucket(12);
        itemLore.add(Text.get("weapon.lore.explosion.title"), 12);
        itemLore.add(Text.format("weapon.lore.explosion.damage", dyn.getRange()), 12);
        itemLore.add(Text.format("weapon.lore.explosion.fuse-time",
                ((double) (dyn.getFuseTime() - dyn.getFuseRandomness())) / 20.0,
                ((double) (dyn.getFuseTime() + dyn.getFuseRandomness())) / 20.0
        ), 12);
        itemLore.add(Text.format("weapon.lore.explosion.range", dyn.getRange()), 12);
    }
}
