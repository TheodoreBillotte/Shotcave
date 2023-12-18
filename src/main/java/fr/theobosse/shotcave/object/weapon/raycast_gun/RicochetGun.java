package fr.theobosse.shotcave.object.weapon.raycast_gun;

import fr.theobosse.shotcave.object.Ricochet;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.LivingEntity;

public class RicochetGun extends RaycastGun  {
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

    @Override
    public void onHit(LivingEntity damager, Damageable victim, Location hitLocation){
        super.onHit(damager, victim, hitLocation);
        if (ricochet == null)
            return;

        this.ricochet.spawn(damager, victim, hitLocation);
    }

}
