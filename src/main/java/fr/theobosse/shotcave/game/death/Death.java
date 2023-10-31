package fr.theobosse.shotcave.game.death;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;


public class Death {
    public static final double FAINT_TIME_MILLIS = 30_000;
    public static final double REVIVE_TIME_MILLIS = 5_000;

    public static Corpse onFaint(Player player) {
        IGamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) {
            LoggerUtil.warning("Death.onFaint: function called on player that is not in a game");
            return null;
        }

        Location deathLocation = GameUtil.findLowestSolidBlock(player.getLocation()).clone().add(0, 0.1, 0);

        double deathTime = System.currentTimeMillis();

        ArmorStand corpse = summonArmorStand(deathLocation, player);
        DataContainer dataContainer = new DataContainer(corpse);
        dataContainer.setString("type", "corpse");
        dataContainer.setString("player", player.getUniqueId().toString());
        dataContainer.setDouble("death-time", System.currentTimeMillis());

        return new Corpse(player, corpse, deathTime, deathLocation);
    }

    private static ArmorStand summonArmorStand(Location location, Player player) {
        assert location.getWorld() != null;
        ArmorStand corpse = location.getWorld().spawn(location.clone().add(new Vector(0, -0.5, 0)), ArmorStand.class);
        // Thanks to https://haselkern.com/Minecraft-ArmorStand/
        // Properties
        corpse.setCustomNameVisible(true);
        corpse.setInvulnerable(true);
        corpse.setArms(true);
        corpse.setBasePlate(false);
        corpse.setGravity(false);
        corpse.setGravity(false);
        corpse.setGlowing(true);

        corpse.setCustomName(Text.get("ui.prompt-sneak-revive"));

        // Pose
        corpse.setRotation(player.getLocation().getYaw(), corpse.getLocation().getPitch());
        corpse.setBodyPose(GameMath.degEulerAngles(11f, 350f, 4f));
        corpse.setHeadPose(GameMath.degEulerAngles(30f, 346f, 29f));
        corpse.setLeftLegPose(GameMath.degEulerAngles(265f, 342f, 25f));
        corpse.setRightLegPose(GameMath.degEulerAngles(259f, 39f, 338f));
        corpse.setLeftArmPose(GameMath.degEulerAngles(327f, 26f, 330f));
        corpse.setRightArmPose(GameMath.degEulerAngles(313f, 35f, 351f));

        EntityEquipment corpseEquipment = corpse.getEquipment();
        assert corpseEquipment != null;

        // Head
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) head.getItemMeta();
        assert skullMeta != null;
        skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(player.getUniqueId()));
        head.setItemMeta(skullMeta);
        corpseEquipment.setHelmet(head);

        // Mimic player equipment
        EntityEquipment playerEquipment = player.getEquipment();
        if (playerEquipment != null) {
            if (playerEquipment.getChestplate() != null)
                corpseEquipment.setChestplate(playerEquipment.getChestplate());
            else
                corpseEquipment.setChestplate(new ItemStack(Material.LEATHER_CHESTPLATE));

            if (playerEquipment.getLeggings() != null)
                corpseEquipment.setLeggings(playerEquipment.getLeggings());
            else
                corpseEquipment.setLeggings(new ItemStack(Material.LEATHER_LEGGINGS));

            if (playerEquipment.getBoots() != null)
                corpseEquipment.setBoots(playerEquipment.getBoots());
            else
                corpseEquipment.setBoots(new ItemStack(Material.LEATHER_BOOTS));
        }
        corpseEquipment.setItemInMainHand(player.getInventory().getItemInMainHand());

        return corpse;
    }
}
