package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.UIManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftItem;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftSnowball;
import org.bukkit.craftbukkit.v1_20_R1.inventory.CraftItemStack;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class Key extends Collectible {

    public Key() {
        super("key", Material.LEVER);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.format("key.label");
    }

    @Override
    public void onPickup(EntityPickupItemEvent event) {
        event.setCancelled(true);
        if (!(event.getEntity() instanceof Player player))
            return;

        Item item = event.getItem();
        ItemStack itemStack = item.getItemStack();
        DataManager itemDataManager = new DataManager(itemStack);
        if (!Collectible.isValidCollectible(itemStack, "key"))
            return;

        ItemStack taggedKey = getItemStack();
        CollectInfo collectInfo = this.giveItem(taggedKey, player);
        if (collectInfo != null) {
            item.remove();

        }
    }

    @Override //TODO
    public CollectInfo giveItem(ItemStack itemStack, Player player) {
        Game game = GameManager.getGame(player);
        ItemStack taggedKey = getItemStack();
        if (game != null) {
            int maxWeapons = game.getStructure().getMaxWeapons();
            if (player.getInventory().getItem(maxWeapons) == null) return null;
            if (player.getInventory().getItem(maxWeapons).getAmount() == 64) return null;

            player.getInventory().setItem(maxWeapons, taggedKey);

        } else {
            player.getInventory().addItem(taggedKey);
        }
        return new CollectInfo(1);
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

        return taggedKey;
        // NMS end
    }
}
