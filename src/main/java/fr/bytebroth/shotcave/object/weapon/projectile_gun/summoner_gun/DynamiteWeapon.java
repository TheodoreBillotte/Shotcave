package fr.bytebroth.shotcave.object.weapon.projectile_gun.summoner_gun;

import fr.bytebroth.shotcave.translation.Text;
import org.bukkit.configuration.ConfigurationSection;

public class DynamiteWeapon extends SummonerGun {
    public DynamiteWeapon(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void initLore() {
        super.initLore();

        itemLore.clearBucket(12);
        itemLore.add(Text.get("weapon.lore.explosion.title"), 12);
    }
}
