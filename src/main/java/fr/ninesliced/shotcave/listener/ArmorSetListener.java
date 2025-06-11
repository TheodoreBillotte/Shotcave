package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.armor.GameArmorEquipEvent;
import fr.ninesliced.shotcave.api.event.armor.GameArmorUnequipEvent;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSet;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStepObject;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.object.armor.set.ArmorSetStepObject;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ArmorSetListener implements Listener {

    @EventHandler
    public void onArmorEquip(GameArmorEquipEvent event) {
        IGamePlayer player = event.getPlayer();
        IArmorObject armor = event.getArmor();
        IArmorSet armorSet = armor.getArmorSet();

        if (armorSet == null)
            return;

        IArmorSetStepObject object = player.getArmorSetStep(armorSet.getId());
        if (object == null) {
            IArmorSetStepObject firstObject = new ArmorSetStepObject(player, armor);
            player.putArmorSetStep(armorSet.getId(), firstObject);
            return;
        }

        object.addStep(armor);
    }

    @EventHandler
    public void onArmorUnequip(GameArmorUnequipEvent event) {
        IGamePlayer player = event.getPlayer();
        IArmorObject armor = event.getArmor();
        IArmorSet armorSet = armor.getArmorSet();

        if (armorSet == null)
            return;

        IArmorSetStepObject object = player.getArmorSetStep(armorSet.getId());
        if (object == null) {
            LoggerUtil.warning("ArmorSetEvent: Player " + player.getName() + " has no armor set step for armor set " + armorSet.getId());
            return;
        }

        if (object.getIndex() == 1) {
            player.putArmorSetStep(armorSet.getId(), null);
            return;
        }

        object.removeStep(armor);
    }
}
