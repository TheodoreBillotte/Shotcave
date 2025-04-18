package fr.ninesliced.shotcave.object.collectible;

import fr.ninesliced.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.collectible.CollectInfo;
import fr.ninesliced.shotcave.api.object.collectible.CollectMethod;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.exception.CannotWearArmorException;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

public class ArmorCollectible extends CollectibleItemStack {
    public ArmorCollectible(ConfigurationSection config) {
        super(config);
    }

    @Override
    public boolean collect(Item item, IGamePlayer player, CollectMethod method) {
        CollectInfo collectInfo = this.giveItem(item, player, method);
        if (collectInfo != null) {
            // Call the event
            GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(player, this, collectInfo.amount());
            Bukkit.getPluginManager().callEvent(event);

            if (collectInfo.amount() > 0)
                item.remove();
            return true;
        }
        return false;
    }

    @Override
    public CollectInfo giveItem(Item item, IGamePlayer player, CollectMethod method) {
        IArmorObject armor = ArmorManager.getInstance().getArmor(item.getItemStack());
        if (armor == null) {
            LoggerUtil.warning("ArmorCollectible.giveItem: item is not Armor");
            return null;
        }
        if (player.getPlayer() == null)
            return null;

        ItemStack oldCollectibleArmor = item.getItemStack().clone();
        ItemStack oldPlayerArmor = player.getArmor(armor.getSlot());
        boolean isOldArmorVoid = (oldPlayerArmor == null || oldPlayerArmor.getType().equals(Material.AIR));
        if (method == CollectMethod.SNEAK && !isOldArmorVoid)
            return null;

        try {
            oldPlayerArmor = player.swapArmor(item.getItemStack(), armor);
        } catch (CannotWearArmorException e) {
            LoggerUtil.warning("ArmorCollectible.giveItem: cannot wear armor");
            return null;
        }

        int amount = 0;
        if (oldPlayerArmor == null || oldPlayerArmor.getType().equals(Material.AIR)) {
            amount = item.getItemStack().getAmount();
        } else {
            item.setItemStack(oldPlayerArmor);
        }
        DataContainer data = new DataContainer(item);
        data.setLong("drop-time-millis", System.currentTimeMillis());
//        UIManager.newNotification(player, Text.format("armor.collected-notif", collectedAmount));
        playEffects(player.getPlayer(), null, 0, GameUtil.getArmorEquipSound(oldCollectibleArmor));
        if (method == CollectMethod.SHOP && !isOldArmorVoid) {
            // Drop item on the floor if shopping while wearing armor
            this.dropItem(player.getGame(), item.getLocation(), amount, oldPlayerArmor);
        }

        return new CollectInfo(amount);
    }
}
