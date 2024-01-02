package fr.bytebroth.shotcave.object.collectible;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.object.collectible.CollectInfo;
import fr.bytebroth.shotcave.api.object.collectible.CollectMethod;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;
import fr.bytebroth.shotcave.tool.VersionMapper;
import fr.bytebroth.shotcave.translation.Text;
import fr.bytebroth.shotcave.ui.UIManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class Key extends CollectibleStack {
    public Key(ConfigurationSection config) {
        super(config);
    }

    @Override
    public String getDroppedName(int amount) {
        if (amount == 1)
            return Text.format("key.label");
        else
            return Text.format("key.label") + " §7(" + amount + ")";
    }

    @Override
    public CollectInfo giveItem(Item item, IGamePlayer gamePlayer, CollectMethod method) {
        IGame game = gamePlayer.getGame();
        Player player = gamePlayer.getPlayer();
        if (player == null)
            return null;

        int maxWeapons = game.getStructure().getMaxWeapons();
        ItemStack invItemStack = player.getInventory().getItem(maxWeapons);

        int playerAmount = (invItemStack == null) ? 0 : invItemStack.getAmount();
        int collectedAmount = getPickupAmount(item, playerAmount, 64);
        if (collectedAmount == 0)
            return null;

        ItemStack newKey = getRawItemStack();
        newKey.setAmount(playerAmount + collectedAmount);
        player.getInventory().setItem(maxWeapons, newKey);

        // Particles & Sound
        UIManager.newNotification(player, Text.format("key.collected-notif", collectedAmount));
        playEffects(player, "key.collected-popup", collectedAmount, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        return new CollectInfo(collectedAmount);
    }

    public ItemStack getRawItemStack() {
        // Collect item
        ItemStack key = new ItemStack(Material.LEVER);

        // NMS begin
        net.minecraft.world.item.ItemStack stack = VersionMapper.itemStackToNMS(key);
        
        CompoundTag canPlaceOnTag = stack.getOrCreateTag();
        ListTag listTag = new ListTag();
        listTag.add(StringTag.valueOf("minecraft:carved_pumpkin"));
        canPlaceOnTag.put("CanPlaceOn", listTag);
        stack.setTag(canPlaceOnTag);

        CompoundTag hideFlagsTag = stack.getOrCreateTag();
        hideFlagsTag.putInt("HideFlags", 16);

        ItemStack taggedKey = VersionMapper.itemStackToBukkit(stack);
        // NMS end

        ItemMeta meta = taggedKey.getItemMeta();
        if (meta == null)
            return taggedKey;

        meta.setDisplayName("§6Key");
        taggedKey.setItemMeta(meta);

        return taggedKey;
    }
}
