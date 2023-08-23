package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.SkullCreator;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class Money extends Collectible {

  public Money() { super("money", Material.EMERALD); }

  @Override
  public String getDroppedName(int amount) {
    return Text.format("money.collectible-label", amount);
  }

  @Override
  public void onPickup(EntityPickupItemEvent event) {
    event.setCancelled(true);
    if (!(event.getEntity() instanceof Player player))
      return;

    // Sanity checks
    Item item = event.getItem();
    ItemStack itemStack = event.getItem().getItemStack();
    DataManager itemDataManager = new DataManager(itemStack);
    if (!Collectible.isValidCollectible(itemStack, "ammo"))
      return;

    Game game = GameManager.getGame(player);
    if (game == null)
      return;

    // Collect item
    item.remove();
    int collectedAmount = itemDataManager.getInt("amount");
    game.addMoney(collectedAmount);
    UIManager.newNotification(
        player, Text.format("money.collected-notif", collectedAmount));

    // Particles & Sound
    Location itemLocation = event.getItem().getLocation();
    player.getWorld().spawnParticle(Particle.CRIT, itemLocation, 10);
    player.getWorld().playSound(itemLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f,
                                1.0f);
    player.getWorld().playSound(itemLocation, Sound.ITEM_ARMOR_EQUIP_IRON, 1.0f,
                                1.0f);

    // Spawn floating text
    spawnFloatingText(player, "money.collected-popup", collectedAmount,
                      itemLocation);
  }
}
