package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;

public class ShopKeeperEntityModule extends GameEntityModule {
    private Weapon weapon;

    public ShopKeeperEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.weapon = WeaponConfigManager.getWeapon(getSection().getString("weapon", "none"));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        data.setBoolean("is-mad", false);

        if (event.getGameEntity() instanceof GameLivingEntity shopKeeper)
            shopKeeper.setSpeed(0);
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!data.getBoolean("is-mad"))
            event.setCancelled(true);
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        if (event.getGamePlayerDamager() == null)
            return;

        IDataContainer data = event.getGameEntity().getDataContainer();
        if (data.getBoolean("is-mad"))
            return;

        data.setBoolean("is-mad", true);
        LivingEntity entity = event.getGameLivingEntity().getLivingEntity();
        if (weapon != null && entity.getEquipment() != null)
            entity.getEquipment().setItemInMainHand(weapon.build());
        event.getGameLivingEntity().setShowHP(true);
        event.getGameLivingEntity().setBaseSpeed();
    }
}
