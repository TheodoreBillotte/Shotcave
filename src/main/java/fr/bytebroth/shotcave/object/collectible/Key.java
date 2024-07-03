package fr.bytebroth.shotcave.object.collectible;

import com.mojang.serialization.Codec;
import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.object.collectible.CollectInfo;
import fr.bytebroth.shotcave.api.object.collectible.CollectMethod;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;
import fr.bytebroth.shotcave.tool.VersionMapper;
import fr.bytebroth.shotcave.translation.Text;
import fr.bytebroth.shotcave.ui.UIManager;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.tags.TagKey;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.stream.Stream;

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
        Material[] materials = new Material[] { Material.CARVED_PUMPKIN };
        StringBuilder itemData = new StringBuilder()
                .append("lever[minecraft:can_place_on={\"blocks\": [");
        for (int i = 0; i < materials.length; i++) {
            itemData.append("\"").append(materials[i].name().toLowerCase()).append("\"");
            if (i < materials.length - 1)
                itemData.append(",");
        }
        itemData.append("]}]");

        ItemStack key = Bukkit.getServer().getItemFactory()
                .createItemStack(itemData.toString());

        ItemMeta meta = key.getItemMeta();
        if (meta == null)
            return key;

        meta.setDisplayName("§6Key");
        meta.setLore(new ArrayList<>() {{
            add("§7A key to open a door.");
        }});
        meta.addItemFlags(ItemFlag.HIDE_PLACED_ON);
        key.setItemMeta(meta);

        return key;
    }
}
