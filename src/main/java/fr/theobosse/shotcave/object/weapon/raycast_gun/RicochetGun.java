package fr.theobosse.shotcave.object.weapon.raycast_gun;

import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.object.Ricochet;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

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
    public void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation){
        super.onHit(damager, victim, hitLocation);
        if (ricochet == null)
            return;

        this.ricochet.spawn(damager, victim, hitLocation);
    }

}
