package fr.ninesliced.shotcave.object.weapon.raycast_gun;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.object.Ricochet;
import fr.ninesliced.shotcave.object.weapon.config.LaserGun;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

public class RicochetGun extends LaserGun {
    private Ricochet ricochet;

    public RicochetGun(ConfigurationSection section) {
        super(section);

        if (!section.contains("ricochet")) {
            LoggerUtil.warning("RicochetGun.onHit: weapon config has no 'ricochet' property given");
            this.ricochet = null;
            return;
        }
        this.ricochet = new Ricochet(section.getConfigurationSection("ricochet"));
    }

//    @Override
//    public void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation){
//        super.onHit(damager, victim, hitLocation);
//        if (ricochet == null)
//            return;
//
//        this.ricochet.spawn(damager, victim, hitLocation);
//    }

    @Override
    public void initLore() {
        super.initLore();

        if (this.ricochet != null) {
            itemLore.add(Text.get("weapon.lore.revenge-shock.title"), 6);
            itemLore.add(Text.format("weapon.lore.revenge-shock.damage", this.ricochet.getDamage()), 6);
            itemLore.add(Text.format("weapon.lore.revenge-shock.number", this.ricochet.getRicochetNumber()), 6);
            itemLore.add(Text.format("weapon.lore.revenge-shock.range", this.ricochet.getRicochetRange()), 6);
        }
    }
}
