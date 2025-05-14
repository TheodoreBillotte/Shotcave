package fr.ninesliced.shotcave.game.death;

import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;


public class CorpseSummoner {
    public static final double DEF_FAINT_TIME_MILLIS = 30_000;
    public static final double DEF_REVIVE_TIME_MILLIS = 5_000;

    public static Corpse onFaint(IGamePlayer gamePlayer, IGameLivingEntity killer) {
        Player player = gamePlayer.getPlayer();
        if (player == null) {
            LoggerUtil.warning("CorpseSummoner.onFaint: Player " + gamePlayer.getOfflinePlayer().getName() + " is not online");
            return null;
        }

        Location deathLocation = GameUtil.findLowestSolidBlock(player.getLocation()).clone().add(0, 0.1, 0);
        double deathTime = System.currentTimeMillis();

        ArmorStand corpse = summonArmorStand(deathLocation, gamePlayer);
        if (corpse == null) {
            LoggerUtil.warning("CorpseSummoner.onFaint: Corpse of player " + gamePlayer.getOfflinePlayer().getName() + " is null");
            return null;
        }

        DataContainer dataContainer = new DataContainer(corpse);
        dataContainer.setString("type", "corpse");
        dataContainer.setString("player", player.getUniqueId().toString());
        dataContainer.setDouble("death-time", System.currentTimeMillis());
        long faintDuration = (long) (DEF_FAINT_TIME_MILLIS + ArmorManager.getInstance().getFaintBonusMillis(gamePlayer));
        dataContainer.setLong("faint-duration", faintDuration);

        return new Corpse(gamePlayer, killer, corpse, deathTime, faintDuration, deathLocation);
    }

    private static ArmorStand summonArmorStand(Location location, IGamePlayer player) {
        assert location.getWorld() != null;
        Player bukkitPlayer = player.getPlayer();
        if (bukkitPlayer == null) {
            LoggerUtil.warning("CorpseSummoner.onFaint: Player " + player.getOfflinePlayer().getName() + " is not online");
            return null;
        }

        ArmorStand corpse = location.getWorld().spawn(location.clone().add(new Vector(0, -0.5, 0)), ArmorStand.class);
        // Thanks to https://haselkern.com/Minecraft-ArmorStand/
        // Properties
        corpse.setCustomNameVisible(true);
        corpse.setInvulnerable(true);
        corpse.setArms(true);
        corpse.setBasePlate(false);
        corpse.setGravity(false);
        corpse.setGravity(false);
        if (player.getGame().getStructure().hasPlayerGlowing())
            corpse.setGlowing(true);

        corpse.setCustomName(Text.get("ui.prompt.sneak-revive"));

        GameMath math = new GameMath(player.getGame().getRandom());

        // Pose
        corpse.setRotation(bukkitPlayer.getLocation().getYaw(), corpse.getLocation().getPitch());
        corpse.setBodyPose(math.degEulerAngles(11f, 350f, 4f));
        corpse.setHeadPose(math.degEulerAngles(30f, 346f, 29f));
        corpse.setLeftLegPose(math.degEulerAngles(265f, 342f, 25f));
        corpse.setRightLegPose(math.degEulerAngles(259f, 39f, 338f));
        corpse.setLeftArmPose(math.degEulerAngles(327f, 26f, 330f));
        corpse.setRightArmPose(math.degEulerAngles(313f, 35f, 351f));

        EntityEquipment corpseEquipment = corpse.getEquipment();
        assert corpseEquipment != null;

        // Head
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) head.getItemMeta();
        assert skullMeta != null;
        skullMeta.setOwningPlayer(bukkitPlayer);
        head.setItemMeta(skullMeta);
        corpseEquipment.setHelmet(head);

        // Mimic player equipment
        EntityEquipment playerEquipment = bukkitPlayer.getEquipment();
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
        corpseEquipment.setItemInMainHand(bukkitPlayer.getInventory().getItemInMainHand());

        return corpse;
    }
}
