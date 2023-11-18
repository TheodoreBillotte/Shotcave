package fr.theobosse.shotcave.objects.collectibles;

import fr.theobosse.shotcave.ArmorManager;
import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.api.objects.collectibles.CollectInfo;
import fr.theobosse.shotcave.api.objects.collectibles.CollectMethod;
import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.exceptions.CannotWearArmorException;
import fr.theobosse.shotcave.objects.armor.Armor;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class ArmorCollectible extends CollectibleItem {
    public ArmorCollectible(String collectibleId, Material material, CollectMethod collectMethod) {
        super(collectibleId, material, collectMethod);
    }
    public ArmorCollectible() {
        super("item", Material.BARRIER, CollectMethod.INSTANT);
    }

    @Override
    public boolean collect(Item item, Player player) {
        IGamePlayer gamePlayer = GameManager.getGamePlayer(player);

        CollectInfo collectInfo = this.giveItem(item, player);
        if (collectInfo != null) {
            // Call the event
            GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(gamePlayer, this, collectInfo.amount());
            Bukkit.getPluginManager().callEvent(event);

            item.remove();
            return true;
        }
        return false;
    }

    @Override
    public CollectInfo giveItem(Item item, Player player) {
        Armor armor = ArmorManager.getArmor(item.getItemStack());
        if (armor == null) {
            LoggerUtil.warning("ArmorCollectible.giveItem: item is not Armor");
            return null;
        }

        IGamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) {
            return null;
        }

        ItemStack oldArmor ;
        try {
            oldArmor = gamePlayer.swapArmor(item.getItemStack(), armor);
        } catch (CannotWearArmorException e) {
            LoggerUtil.warning("ArmorCollectible.giveItem: cannot wear armor");
            return null;
        }

        item.setItemStack(oldArmor);
        return new CollectInfo(item.getItemStack().getAmount());
    }
}
