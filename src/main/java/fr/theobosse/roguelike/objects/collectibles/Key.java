package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.ItemBuilder;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.UIManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftItem;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftSnowball;
import org.bukkit.craftbukkit.v1_20_R1.inventory.CraftItemStack;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Objects;
import java.util.UUID;

public class Key extends Collectible {

    public Key() {
        super("key", Material.LEVER);
    }

    @Override
    public String getDroppedName(int amount) {
        if (amount == 1)
            return Text.format("key.label");
        else
            return Text.format("key.label") + " §7(" + amount + ")";
    }

    @Override
    public void onPickup(EntityPickupItemEvent event) {
        event.setCancelled(true);
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Item item = event.getItem();
        ItemStack itemStack = item.getItemStack();
        DataManager itemDataManager = new DataManager(itemStack);
        if (!Collectible.isValidCollectible(itemStack, "key")) {
            return;
        }

        CollectInfo collectInfo = this.giveItem(itemStack, player);

        DataManager itemData = new DataManager(itemStack); // TODO: make a generic onPickup function to simplify the code
        if (collectInfo != null) {
            int totalItemAmount = getTotalItemAmount(itemStack);
            if (collectInfo.amount() >= itemData.getInt("amount"))
                item.remove();
            else {
                item.remove();
                this.spawnItem(item.getLocation(), totalItemAmount - collectInfo.amount());
            }
        }
    }

    @Override
    public CollectInfo giveItem(ItemStack keyItemStack, Player player) {
        Game game = GameManager.getGame(player);

        if (game != null) {
            int maxWeapons = game.getStructure().getMaxWeapons();
            ItemStack invItemStack = player.getInventory().getItem(maxWeapons);

            int playerAmount = (invItemStack == null) ? 0 : invItemStack.getAmount();
            int collectedAmount = getPickupAmount(keyItemStack, playerAmount, 64);
            if (collectedAmount == 0)
                return null;

            ItemStack newKey = getItemStack();
            newKey.setAmount(playerAmount + collectedAmount);
            player.getInventory().setItem(maxWeapons, newKey);

            // Particles & Sound
            UIManager.newNotification(player, Text.format("key.collected-notif", collectedAmount));
            playEffects(player, "key.collected-popup", collectedAmount, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);

            return new CollectInfo(collectedAmount);

        } else {
            int itemAmount = getTotalItemAmount(keyItemStack);
            ItemStack newKey = getItemStack();
            newKey.setAmount(itemAmount);
            player.getInventory().addItem(newKey);

            return new CollectInfo(itemAmount);
        }
    }

    public ItemStack getItemStack() {
        // Collect item
        ItemStack key = new ItemStack(Material.LEVER);

        // NMS begin
        net.minecraft.world.item.ItemStack stack = CraftItemStack.asNMSCopy(key);

        ListTag listTag = new ListTag();
        listTag.add(StringTag.valueOf("minecraft:lodestone"));

        CompoundTag placeable = stack.getOrCreateTag();
        placeable.put("CanPlaceOn", listTag);
        stack.setTag(placeable);
        ItemStack taggedKey = CraftItemStack.asCraftMirror(stack);

        // NMS end
        ItemMeta meta = taggedKey.getItemMeta();

        meta.setDisplayName("§6Key");

        taggedKey.setItemMeta(meta);

        return taggedKey;
    }
}
