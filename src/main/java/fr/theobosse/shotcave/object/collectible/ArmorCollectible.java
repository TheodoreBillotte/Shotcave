package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.exception.CannotWearArmorException;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

public class ArmorCollectible extends CollectibleItem {
    public ArmorCollectible(String collectibleId, Material material, CollectMethod collectMethod) {
        super(collectibleId, material, collectMethod);
    }
    public ArmorCollectible() {
        super("item", Material.BARRIER, CollectMethod.SNEAK_OR_CLICK);
    }

    @Override
    public boolean collect(Item item, IGamePlayer player) {
        CollectInfo collectInfo = this.giveItem(item, player);
        if (collectInfo != null) {
            // Call the event
            GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(player, this, collectInfo.amount());
            Bukkit.getPluginManager().callEvent(event);

            item.remove();
            return true;
        }
        return false;
    }

    @Override
    public CollectInfo giveItem(Item item, IGamePlayer player) {
        Armor armor = ArmorManager.getArmor(item.getItemStack());
        if (armor == null) {
            LoggerUtil.warning("ArmorCollectible.giveItem: item is not Armor");
            return null;
        }

        ItemStack oldArmor ;
        try {
            oldArmor = player.swapArmor(item.getItemStack(), armor);
        } catch (CannotWearArmorException e) {
            LoggerUtil.warning("ArmorCollectible.giveItem: cannot wear armor");
            return null;
        }

        item.setItemStack(oldArmor);
        return new CollectInfo(item.getItemStack().getAmount());
    }
}
