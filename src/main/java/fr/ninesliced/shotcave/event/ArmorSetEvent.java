package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.armor.GameArmorEquipEvent;
import fr.ninesliced.shotcave.api.event.armor.GameArmorUnequipEvent;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSet;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStep;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStepObject;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.tool.Tuple;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ArmorSetEvent implements Listener {

    @EventHandler
    public void onArmorEquip(GameArmorEquipEvent event) {
        IGamePlayer player = event.getPlayer();
        IArmorObject armor = event.getArmor();
        IArmorSet armorSet = armor.getArmorSet();

        if (armorSet == null)
            return;

        Tuple<IArmorSetStepObject, IArmorSetStepObject> object = player.getArmorSetStep(armorSet.getId());
        if (object == null) {
            IArmorSetStepObject defaultObject = armorSet.getDefaultStep().apply(player);
            IArmorSetStepObject firstObject = armorSet.getStep(1).apply(player);
            player.putArmorSetStep(armorSet.getId(), defaultObject, firstObject);
            return;
        }

        int step = object.getB().getIndex() + 1;
        IArmorSetStep nextStep = armorSet.getStep(step);
        if (nextStep == null) {
            player.putArmorSetStep(armorSet.getId(), null, null);
            LoggerUtil.warning("ArmorSetEvent: Player " + player.getName() + " has reached the maximum step of armor set " + armorSet.getId() + " (" + step + ")");
            return;
        }

        IArmorSetStepObject nextObject = nextStep.apply(player);
        if (nextObject == null) {
            LoggerUtil.warning("ArmorSetEvent: Player " + player.getName() + " has reached the maximum step of armor set " + armorSet.getId() + " (" + step + ")");
            return;
        }

        object.setB(nextObject);
    }

    @EventHandler
    public void onArmorUnequip(GameArmorUnequipEvent event) {
        IGamePlayer player = event.getPlayer();
        IArmorObject armor = event.getArmor();
        IArmorSet armorSet = armor.getArmorSet();

        if (armorSet == null)
            return;

        Tuple<IArmorSetStepObject, IArmorSetStepObject> object = player.getArmorSetStep(armorSet.getId());
        if (object == null) {
            LoggerUtil.warning("ArmorSetEvent: Player " + player.getName() + " has no armor set step for armor set " + armorSet.getId());
            return;
        }

        int step = object.getB().getIndex() - 1;
        IArmorSetStep nextStep = armorSet.getStep(step);
        if (nextStep == null) {
            player.putArmorSetStep(armorSet.getId(), null, null);
            LoggerUtil.warning("ArmorSetEvent: Player " + player.getName() + " has reached the minimum step of armor set " + armorSet.getId() + " (" + step + ")");
            return;
        }

        IArmorSetStepObject nextObject = nextStep.apply(player);
        if (nextObject == null) {
            LoggerUtil.warning("ArmorSetEvent: Player " + player.getName() + " has reached the minimum step of armor set " + armorSet.getId() + " (" + step + ")");
            return;
        }

        object.setB(nextObject);
    }
}
