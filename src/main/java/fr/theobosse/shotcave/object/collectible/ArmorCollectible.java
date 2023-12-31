package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.exception.CannotWearArmorException;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

public class ArmorCollectible extends CollectibleItem {
    public ArmorCollectible(String collectibleId, Material material, CollectMethod collectMethod) {
        super(collectibleId, material, collectMethod);
    }
    public ArmorCollectible() {
        super("armor", Material.BARRIER, CollectMethod.SNEAK_OR_CLICK);
    }

    @Override
    public boolean collect(Item item, IGamePlayer player, CollectMethod method) {
        CollectInfo collectInfo = this.giveItem(item, player, method);
        player.getPlayer().sendMessage("collect info : " + collectInfo.amount());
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
        ItemStack oldPlayerArmor = player.getArmor(armor.getSlot(), player.getPlayer().getEquipment());
        LoggerUtil.broadcast("old armor " + oldPlayerArmor);
        if (!(oldPlayerArmor == null || oldPlayerArmor.getType().equals(Material.AIR)) && method.isSneak())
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
        playEffects(player.getPlayer(), null, 0, switch (oldCollectibleArmor.getType()) {
            case CHAINMAIL_HELMET, CHAINMAIL_CHESTPLATE, CHAINMAIL_LEGGINGS, CHAINMAIL_BOOTS -> Sound.ITEM_ARMOR_EQUIP_CHAIN;
            case IRON_HELMET, IRON_CHESTPLATE, IRON_LEGGINGS, IRON_BOOTS -> Sound.ITEM_ARMOR_EQUIP_IRON;
            case GOLDEN_HELMET, GOLDEN_CHESTPLATE, GOLDEN_LEGGINGS, GOLDEN_BOOTS -> Sound.ITEM_ARMOR_EQUIP_GOLD;
            case DIAMOND_HELMET, DIAMOND_CHESTPLATE, DIAMOND_LEGGINGS, DIAMOND_BOOTS -> Sound.ITEM_ARMOR_EQUIP_DIAMOND;
            case NETHERITE_HELMET, NETHERITE_CHESTPLATE, NETHERITE_LEGGINGS, NETHERITE_BOOTS -> Sound.ITEM_ARMOR_EQUIP_NETHERITE;
            default -> Sound.ITEM_ARMOR_EQUIP_LEATHER;
        });
        return new CollectInfo(amount);
    }
}
