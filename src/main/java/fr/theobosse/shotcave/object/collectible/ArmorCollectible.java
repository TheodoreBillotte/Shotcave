package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.exception.CannotWearArmorException;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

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
        Armor armor = ArmorManager.getArmor(item.getItemStack());
        if (armor == null) {
            LoggerUtil.warning("ArmorCollectible.giveItem: item is not Armor");
            return null;
        }
        if (player.getPlayer() == null)
            return null;

        ItemStack oldCollectibleArmor = item.getItemStack().clone();
        ItemStack oldPlayerArmor = player.getArmor(armor.getSlot());
        boolean isOldArmorVoid = (oldPlayerArmor == null || oldPlayerArmor.getType().equals(Material.AIR));
        if (method.isSneak() && !isOldArmorVoid)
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
        if (method.isShop() && !isOldArmorVoid) {
            // Drop item on the floor if shopping while wearing armor
            this.dropItem(player.getGame(), item.getLocation(), amount, oldPlayerArmor);
        }

        return new CollectInfo(amount);
    }
}
