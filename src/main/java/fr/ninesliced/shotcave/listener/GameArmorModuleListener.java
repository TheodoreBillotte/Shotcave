package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.armor.GameArmorEquipEvent;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameArmorModuleListener implements Listener {

    @EventHandler
    public void onArmorEquip(GameArmorEquipEvent event) {
        ModuleUtil.callEntityModuleEvent(event, event.getPlayer());
    }

    @EventHandler
    public void onArmorUnequip(GameArmorEquipEvent event) {
        ModuleUtil.callEntityModuleEvent(event, event.getPlayer());
    }
}
