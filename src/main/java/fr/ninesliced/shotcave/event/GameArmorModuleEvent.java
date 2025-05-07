package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.armor.GameArmorEquipEvent;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameArmorModuleEvent implements Listener {

    @EventHandler
    public void onArmorEquip(GameArmorEquipEvent event) {
        ModuleUtil.callEntityModuleEvent(event, event.getPlayer());
    }

    @EventHandler
    public void onArmorUnequip(GameArmorEquipEvent event) {
        ModuleUtil.callEntityModuleEvent(event, event.getPlayer());
    }
}
