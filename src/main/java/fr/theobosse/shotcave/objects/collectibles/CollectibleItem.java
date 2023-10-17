package fr.theobosse.shotcave.objects.collectibles;

import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.objects.collectibles.CollectInfo;
import fr.theobosse.shotcave.api.objects.collectibles.CollectMethod;
import fr.theobosse.shotcave.api.manager.GameManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class CollectibleItem extends Collectible {
    public CollectibleItem(String collectibleId, Material material, CollectMethod collectMethod) {
        super(collectibleId, material, collectMethod);
    }
    public CollectibleItem() {
        super("item", Material.BARRIER, CollectMethod.INSTANT);
    }

    @Override
    public String getDroppedName(int amount) {
        return null;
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
        IGamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) {
            player.getInventory().addItem(item.getItemStack());
        } else {
            boolean success = gamePlayer.giveItem(item.getItemStack());
            if (!success)
                return null;
        }

        return new CollectInfo(item.getItemStack().getAmount()); // TODO: adapt number collected
    }

//    @Override
//    public ItemStack getItemStack() {
//        return SkullCreator.itemFromUrl("http://textures.minecraft.net/texture/601018c11df6c3de73ca99cd181fcb5ae09a7d0af73cb5c10f9e6831433751e");
//    }
}
