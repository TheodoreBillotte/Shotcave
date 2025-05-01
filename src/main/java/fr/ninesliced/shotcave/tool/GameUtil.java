package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.*;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.StringUtil;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.*;

public class GameUtil {
    static final double maxRaytraceDistance = 32;

    @Nullable
    public static IGame attemptToGetGameToJoin(Player player, String gameName) {
        IGame game = GameManager.getInstance().getGame(player);
        if (game != null) {
            Text.sendMessage(player, "command.game.already-in-game");
            return null;
        }

        Player target = player.getServer().getPlayer(gameName);
        if (target == null) {
            Text.sendMessageFormat(player, "command.generic.invalid-player", gameName);
            return null;
        }

        game = GameManager.getInstance().getGame(target);
        if (game == null) {
            Text.sendMessage(player, "command.game.not-in-game-other");
            return null;
        }

        return game;
    }

    public static int getEPF(PlayerInventory inv) {
        // Thanks to https://www.spigotmc.org/threads/tutorial-calculating-damage-taken-by-a-player-manually.424680/
        ItemStack helm = inv.getHelmet();
        ItemStack chest = inv.getChestplate();
        ItemStack legs = inv.getLeggings();
        ItemStack boot = inv.getBoots();

        return (helm != null ? helm.getEnchantmentLevel(Enchantment.SHARPNESS) : 0) +
                (chest != null ? chest.getEnchantmentLevel(Enchantment.SHARPNESS) : 0) +
                (legs != null ? legs.getEnchantmentLevel(Enchantment.SHARPNESS) : 0) +
                (boot != null ? boot.getEnchantmentLevel(Enchantment.SHARPNESS) : 0);
    }

    public static void spawnParticleAtBoundingBox(Entity entity, Particle particle) {
        spawnParticleAtBoundingBox(entity, particle, 7);
    }
    public static void spawnParticleAtBoundingBox(Entity entity, Particle particle, int count) {
        entity.getWorld().spawnParticle(
                particle,
                entity.getLocation().clone().add(0, entity.getHeight() / 2, 0),
                count,
                entity.getWidth() / 2,
                entity.getHeight() / 2,
                entity.getWidth() / 2,
                0
        );
    }

    public static void spawnColoredParticleAtBoundingBox(Entity entity, Particle particle, Color color) {
        spawnColoredParticleAtBoundingBox(entity, particle, color, 7);
    }

    public static void spawnColoredParticleAtBoundingBox(Entity entity, Particle particle, Color color, int count) {
        entity.getWorld().spawnParticle(
                particle,
                entity.getLocation().clone().add(0, entity.getHeight() / 2, 0),
                count,
                entity.getWidth() / 2,
                entity.getHeight() / 2,
                entity.getWidth() / 2,
                0,
                color
        );
    }

    /**
     * Returns an array of the child files for a given `path`.
     * @param path The folder to look for.
     * @return An array of the child files of the folder, or `null` if the folder doesn't exist, or if no files were found.
     */
    @Nullable
    public static File[] listChildFiles(String path) {
        File folder = new File(Shotcave.instance.getDataFolder(), path);
        if (!folder.exists()) {
            return null;
        }
        return folder.listFiles();
    }

    @Nullable
    public static Set<String> listChildFileNames(String path) {
        File[] files = listChildFiles(path);
        if (files == null)
            return null;

        Set<String> fileNames = new HashSet<>();
        for (File file: files) {
            fileNames.add(file.getName().split("\\.")[0]);
        }
        return fileNames;
    }


    public static Location findLowestSolidBlock(Location location) {
        World world = location.getWorld();
        assert world != null;
        RayTraceResult result = world.rayTraceBlocks(location, new Vector(0, -1, 0), maxRaytraceDistance, FluidCollisionMode.NEVER);
        if (result != null)
            return result.getHitPosition().toLocation(world);
        return location;
    }

    public static String formatTimeMillis(double timeMillis) {
        double secs = timeMillis/1000;
        String secsStr = String.valueOf(((int) Math.floor(secs)) % 60);
        return (int) Math.floor(secs/60) + ":" + (secsStr.length() == 1 ? ("0" + secsStr) : secsStr);
    }

    public static List<String> getCommandCompletions(String arg, String... possibilities) {
        return getCommandCompletions(arg, new ArrayList<>(List.of(possibilities)));
    }

    public static List<String> getCommandCompletions(String arg, Collection<String> possibilities) {
        return getCommandCompletions(arg, new ArrayList<>(possibilities));
    }

    public static List<String> getCommandCompletions(String arg, ArrayList<String> possibilities) {
        ArrayList<String> completions = new ArrayList<>();
        StringUtil.copyPartialMatches(arg, possibilities, completions);
        Collections.sort(completions);
        return completions;
    }

    /**
     * Does a raytrace to determine the location of melee damage on a specific entity
     * @param damager The player
     * @param victim The victim
     * @return The location of the damage or `null` if no point was found
     */
    @Nullable
    public static Location raytraceDamageLocation(IGameEntity damager, IGameLivingEntity victim) {
        if (!(damager instanceof IGameLivingEntity living) || victim == null)
            return null;
        LivingEntity damagerEntity = living.getLivingEntity();

        RayTraceResult result = damagerEntity.getWorld().rayTraceEntities(
                damagerEntity.getEyeLocation(), damagerEntity.getEyeLocation().getDirection(), 5, 0, (ent) -> (ent == victim.getEntity())
        );
        if (result != null) {
            return result.getHitPosition().toLocation(damagerEntity.getWorld());
        }
        return null;
    }

    public static Location getLocationPointingAt(Location inputLoc, Entity nearbyEnt) {
        Vector direction = nearbyEnt.getLocation().toVector().clone().subtract(inputLoc.toVector().clone());
        if (!direction.isZero())
            direction = direction.normalize();
        else
            direction = new Vector(1, 0, 0);
        return inputLoc.clone().setDirection(direction);
    }

    public static IGameAlly getNearestAttackableAlly(Location loc, double range) {
        IGameAlly nearest = null;
        double nearestDist = Double.POSITIVE_INFINITY;

        if (loc.getWorld() == null)
            return null;

        for (Entity nearbyEnt: loc.getWorld().getNearbyEntities(loc, range, range, range)) {
            IGameLivingEntity nearbyGameEnt = GameManager.getInstance().getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameAlly ally) || !ally.isAlive())
                continue;
            if (nearbyGameEnt instanceof IGamePlayer gamePlayer) {
                if (!gamePlayer.isAlive())
                    continue;
                if (gamePlayer.getPlayer() != null && (
                        gamePlayer.getPlayer().getGameMode().equals(GameMode.SPECTATOR) ||
                        gamePlayer.getPlayer().getGameMode().equals(GameMode.CREATIVE)
                ))
                    continue;
            }

            double distSqr = nearbyEnt.getLocation().distanceSquared(loc);

            if (distSqr < nearestDist) {
                nearest = ally;
                nearestDist = distSqr;
            }
        }
        return nearest;
    }

    public static List<IGameAlly> getNearbyAllies(Location loc, double range) {
        List<IGameAlly> nearby = new ArrayList<>();

        if (loc.getWorld() == null)
            return nearby;

        for (Entity nearbyEnt: loc.getWorld().getNearbyEntities(loc, range, range, range)) {
            IGameLivingEntity nearbyGameEnt = GameManager.getInstance().getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameAlly ally) || !ally.isAlive())
                continue;
            if (nearbyGameEnt instanceof IGamePlayer gamePlayer) {
                if (!gamePlayer.isAlive())
                    continue;
                if (gamePlayer.getPlayer() != null && (
                        gamePlayer.getPlayer().getGameMode().equals(GameMode.SPECTATOR) ||
                        gamePlayer.getPlayer().getGameMode().equals(GameMode.CREATIVE)
                ))
                    continue;
            }

            nearby.add(ally);
        }
        return nearby;
    }

    public static IGamePlayer getNearestGamePlayer(Location loc, double range) {
        IGamePlayer nearest = null;
        double nearestDist = Double.POSITIVE_INFINITY;

        if (loc.getWorld() == null)
            return null;

        for (Entity nearbyEnt: loc.getWorld().getNearbyEntities(loc, range, range, range)) {
            IGameLivingEntity nearbyGameEnt = GameManager.getInstance().getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGamePlayer player) || !player.isAlive())
                continue;
            if (player.getPlayer() != null && (
                    player.getPlayer().getGameMode().equals(GameMode.SPECTATOR) ||
                    player.getPlayer().getGameMode().equals(GameMode.CREATIVE)
            ))
                continue;

            double distSqr = nearbyEnt.getLocation().distanceSquared(loc);

            if (distSqr < nearestDist) {
                nearest = player;
                nearestDist = distSqr;
            }
        }
        return nearest;
    }

    public static List<IGamePlayer> getNearbyGamePlayers(Location loc, double range) {
        List<IGamePlayer> nearby = new ArrayList<>();

        if (loc.getWorld() == null)
            return nearby;

        for (Entity nearbyEnt: loc.getWorld().getNearbyEntities(loc, range, range, range)) {
            IGameLivingEntity nearbyGameEnt = GameManager.getInstance().getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGamePlayer player) || !player.isAlive())
                continue;
            if (player.getPlayer() != null && (
                    player.getPlayer().getGameMode().equals(GameMode.SPECTATOR) ||
                    player.getPlayer().getGameMode().equals(GameMode.CREATIVE)
            ))
                continue;

            nearby.add(player);
        }
        return nearby;
    }

    public static List<IGameEntity> getNearbyEntities(Location loc, double range) {
        List<IGameEntity> nearby = new ArrayList<>();

        if (loc.getWorld() == null)
            return nearby;

        for (Entity nearbyEnt: loc.getWorld().getNearbyEntities(loc, range, range, range)) {
            IGameEntity nearbyGameEnt = GameManager.getInstance().getGameEntity(nearbyEnt);
            if (nearbyGameEnt == null)
                continue;

            nearby.add(nearbyGameEnt);
        }
        return nearby;
    }

    public static IGameEnemy getNearestAttackableEnemy(Location loc, double range)
    {
        IGameEnemy nearest = null;
        double nearestDist = Double.POSITIVE_INFINITY;

        if (loc.getWorld() == null)
            return null;

        for (Entity nearbyEnt: loc.getWorld().getNearbyEntities(loc, range, range, range)) {
            IGameLivingEntity nearbyGameEnt = GameManager.getInstance().getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameEnemy enemy) || !nearbyGameEnt.isAlive())
                continue;

            double distSqr = nearbyEnt.getLocation().distanceSquared(loc);

            if (distSqr < nearestDist) {
                nearest = enemy;
                nearestDist = distSqr;
            }
        }
        return nearest;
    }

    public static List<IGameEnemy> getNearbyEnemies(Location loc, double range) {
        List<IGameEnemy> nearby = new ArrayList<>();

        if (loc.getWorld() == null)
            return nearby;

        for (Entity nearbyEnt: loc.getWorld().getNearbyEntities(loc, range, range, range)) {
            IGameLivingEntity nearbyGameEnt = GameManager.getInstance().getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameEnemy enemy) || !nearbyGameEnt.isAlive())
                continue;

            nearby.add(enemy);
        }
        return nearby;
    }

    public static int millisToTicks(long millis) {
        return (int) (millis / 50);
    }
    public static long ticksToMillis(int ticks) {
        return 50L * ((long) ticks);
//        return (1000L * ((long) ticks)) / 20L;
    }

    public static double ticksToSeconds(int ticks) {
        return ((double) ticks) / 20;
    }

    /**
     * H is given on [0->1]. S and V are given on [0->1].
     * RGB are each returned on [0->1].<br>
     * <a href="http://www.java2s.com/Code/Java/2D-Graphics-GUI/HSVtoRGB.htm">Source code</a>
     * @param h The hue
     * @param s The saturation
     * @param v The value
     * @return The corresponding color
     */
    public static Color HSVtoRGB(double h, double s, double v)
    {
        double m, n, f;
        int i;

        double[] hsv = new double[3];
        double[] rgb = new double[3];

        hsv[0] = (h*6) % 6;
        hsv[1] = s;
        hsv[2] = v;

//        if (hsv[0] == -1)
//        {
//            rgb[0] = rgb[1] = rgb[2] = hsv[2];
//            return Color.fromRGB((int) (255*rgb[0]), ((int) (255*rgb[1])), ((int) (255*rgb[2])));
//        }
        i = (int) (Math.floor(hsv[0]));
        f = hsv[0] - i;
        if (i % 2 == 0)
        {
            f = 1 - f; // if i is even
        }
        m = hsv[2] * (1 - hsv[1]);
        n = hsv[2] * (1 - hsv[1] * f);
        switch (i)
        {
            case 6:
            case 0:
                rgb[0] = hsv[2];
                rgb[1] = n;
                rgb[2] = m;
                break;
            case 1:
                rgb[0] = n;
                rgb[1] = hsv[2];
                rgb[2] = m;
                break;
            case 2:
                rgb[0] = m;
                rgb[1] = hsv[2];
                rgb[2] = n;
                break;
            case 3:
                rgb[0] = m;
                rgb[1] = n;
                rgb[2] = hsv[2];
                break;
            case 4:
                rgb[0] = n;
                rgb[1] = m;
                rgb[2] = hsv[2];
                break;
            case 5:
                rgb[0] = hsv[2];
                rgb[1] = m;
                rgb[2] = n;
                break;
        }

        return Color.fromRGB((int) (255*rgb[0]), ((int) (255*rgb[1])), ((int) (255*rgb[2])));

    }

    public static double lerp(double a, double b, double t){
        return a + t * (b - a);
    }
    public static double easeOutQuad(double a, double b, double t) {
        return a + (1 - (t-1)*(t-1)) * (b - a);
    }
    public static double easeOutQuartic(double a, double b, double t) {
        return a + (1 - (t-1)*(t-1)*(t-1)*(t-1)) * (b - a);
    }

    @NotNull
    public static Sound getArmorEquipSound(ItemStack armor) {
        return switch (armor.getType()) {
            case CHAINMAIL_HELMET, CHAINMAIL_CHESTPLATE, CHAINMAIL_LEGGINGS, CHAINMAIL_BOOTS ->
                    Sound.ITEM_ARMOR_EQUIP_CHAIN;
            case IRON_HELMET, IRON_CHESTPLATE, IRON_LEGGINGS, IRON_BOOTS -> Sound.ITEM_ARMOR_EQUIP_IRON;
            case GOLDEN_HELMET, GOLDEN_CHESTPLATE, GOLDEN_LEGGINGS, GOLDEN_BOOTS -> Sound.ITEM_ARMOR_EQUIP_GOLD;
            case DIAMOND_HELMET, DIAMOND_CHESTPLATE, DIAMOND_LEGGINGS, DIAMOND_BOOTS -> Sound.ITEM_ARMOR_EQUIP_DIAMOND;
            case NETHERITE_HELMET, NETHERITE_CHESTPLATE, NETHERITE_LEGGINGS, NETHERITE_BOOTS ->
                    Sound.ITEM_ARMOR_EQUIP_NETHERITE;
            default -> Sound.ITEM_ARMOR_EQUIP_LEATHER;
        };
    }

    @Nullable
    public static Sound getSound(String name) {
        NamespacedKey key = NamespacedKey.fromString(name.toLowerCase(Locale.ROOT));
        Sound sound = key != null ? Registry.SOUNDS.get(key) : null;

        if (sound == null) {
            try {
                sound = (Sound) Sound.class.getField(name).get(null);
            } catch (IllegalAccessException | NoSuchFieldException ignored) {}
        }
        return sound;
    }

    @Nullable
    public static Enchantment getEnchantment(String enchantment) {
        NamespacedKey key = NamespacedKey.fromString(enchantment.toLowerCase(Locale.ROOT));
        if (key == null)
            return null;

        return Registry.ENCHANTMENT.get(key);
    }

    @Nullable
    public static PotionEffectType getPotionEffectType(String potionEffect) {
        NamespacedKey key = NamespacedKey.fromString(potionEffect.toLowerCase(Locale.ROOT));
        if (key == null)
            return null;

        return Registry.EFFECT.get(key);
    }
}
