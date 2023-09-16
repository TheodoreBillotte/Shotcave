package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.Room;
import fr.theobosse.roguelike.generation.generators.MazeInfo;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.objects.weapons.WeaponSlot;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

public class GamePlayerEvent implements Listener {
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return;

        player.setBedSpawnLocation(player.getLocation(), true);
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.getDrops().clear();
        event.setDeathMessage(null);

        Location deathLocation = event.getEntity().getLocation();
        gamePlayer.onFaint();
        player.spigot().respawn();
        Bukkit.getScheduler().runTaskLater(RogueLike.instance, () -> player.teleport(deathLocation), 4);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void playerDamaged(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager && event.getEntity() instanceof Player victim))
            return;
        if (GameManager.getGame(damager) == null || GameManager.getGame(victim) == null)
            return;
        if (GameManager.getGame(damager) == GameManager.getGame(victim)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onStarve(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return;
        event.setFoodLevel(20);
    }

    @EventHandler
    public void onRegen(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return;
        event.setCancelled(!gamePlayer.getGame().getStructure().canRegen());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteractWorld(PlayerInteractEvent event) {
        GamePlayer gamePlayer = GameManager.getGamePlayer(event.getPlayer());
        if (gamePlayer == null || event.getClickedBlock() == null)
            return;

        Material blockType = event.getClickedBlock().getType();
        if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && (
                blockType.equals(Material.CAVE_VINES) || blockType.equals(Material.CAVE_VINES_PLANT) ||
                blockType.equals(Material.BARREL)
        )) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableOffHand(PlayerSwapHandItemsEvent event) {
        if (GameManager.isGamePlayer(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler
    public void disableArmorStandInteractions(PlayerArmorStandManipulateEvent event) {
        if (GameManager.isGamePlayer(event.getPlayer()))
            event.setCancelled(true);
    }


    @EventHandler(priority = EventPriority.LOW)
    public void limitWeaponSlots(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        ItemStack itemStack = event.getItem().getItemStack();

        // Check if player item is weapon
        if (gamePlayer == null || !Weapon.isWeapon(itemStack))
            return;
        if (gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);
        boolean success = gamePlayer.giveWeapon(itemStack);
        if (success) {
            event.getItem().remove();
        }
    }

    @EventHandler
    public void inventoryWeaponMoveEvent(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;
        int slot = event.getSlot();
        int hotbarSlot = event.getHotbarButton();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);

        if (gamePlayer == null)
            return;
        int maxWeapons = gamePlayer.getGame().getStructure().getMaxWeapons();
        if ((slot < maxWeapons ||
                ((event.getAction().equals(InventoryAction.HOTBAR_SWAP) || event.getAction().equals(InventoryAction.HOTBAR_MOVE_AND_READD))
                        && hotbarSlot < maxWeapons))
                && !gamePlayer.isGhost()) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onWeaponDrop(PlayerDropItemEvent event) {
        ItemStack itemStack = event.getItemDrop().getItemStack();
        Player player = event.getPlayer();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (itemStack.getType().equals(Material.GRAY_DYE))
            event.setCancelled(true);
        if (gamePlayer == null || !Weapon.isWeapon(itemStack))
            return;
        if (gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }

        for (int i = 0; i < gamePlayer.getGame().getStructure().getMaxWeapons(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item == null || item.getType().equals(Material.AIR)) {
                player.getInventory().setItem(i, WeaponSlot.getItem(i));
                return;
            }
        }
    }

    @EventHandler
    public void playerFallDamageEvent(EntityDamageEvent event) {
        if (!event.getCause().equals(EntityDamageEvent.DamageCause.FALL) || !(event.getEntity() instanceof Player player))
            return;
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void playerDamageGameEnded(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) return;
        if (!gamePlayer.getGame().getState().equals(Game.GameState.IN_GAME)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void gamePlayerJoinEvent(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) return;
        player.setGameMode(GameMode.ADVENTURE);
        gamePlayer.onDeath();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerDrop(PlayerDropItemEvent event) {
        GamePlayer gamePlayer = GameManager.getGamePlayer(event.getPlayer());
        if (gamePlayer == null) return;

        Item item = event.getItemDrop();
        item.setGlowing(true);
        item.setInvulnerable(true);
        gamePlayer.getGame().getEntities().add(item);
    }

    @EventHandler
    public void disableItemDurability(PlayerItemDamageEvent event) {
        Weapon weapon = Weapon.getWeapon(event.getPlayer());
        if (weapon != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void doorOpenEvent(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || !event.getAction().equals(Action.RIGHT_CLICK_BLOCK) || !block.getType().equals(Material.LEVER))
            return;
        GamePlayer gamePlayer = GameManager.getGamePlayer(event.getPlayer());
        if (gamePlayer == null) return;
        Game game = gamePlayer.getGame();
        if (game == null) return;
        MazeInfo mazeInfo = game.getGenerationInfos().get(game.getCurrentLevel());
        Location dungeonLoc = game.getDungeonSpawn().clone();
        if (mazeInfo == null) return;
        Vector2i relativePos = new Vector2i((block.getX() - dungeonLoc.getBlockX()) / 4, (block.getZ() - dungeonLoc.getBlockZ()) / 4);
        if (relativePos.x < 0 || relativePos.y < 0 || relativePos.x >= mazeInfo.maze().length || relativePos.y >= mazeInfo.maze().length || mazeInfo.maze()[relativePos.x][relativePos.y] != DungeonGenerator.GenerationRoomType.DOOR)
            return;
        Level level = game.getStructure().getLevels().get(game.getCurrentLevel());
        MazeInfo info = game.getGenerationInfos().get(game.getCurrentLevel());
        Room room = level.getRooms()[Room.RoomType.DOOR_OPEN.ordinal()].get(0);

        int rotation = getRotation(relativePos, mazeInfo);
        dungeonLoc.setY(info.entrance().y);
        DungeonGenerator.spawnRoom(game, level, room, rotation, dungeonLoc, relativePos.x, relativePos.y);
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_IRON_DOOR_OPEN, 1, 1);
        Bukkit.getScheduler().runTask(RogueLike.instance, () -> block.setType(Material.AIR));
    }

    private static int getRotation(Vector2i relativePos, MazeInfo mazeInfo) {
        if ((relativePos.x == mazeInfo.maze().length - 1 || mazeInfo.maze()[relativePos.x + 1][relativePos.y] == DungeonGenerator.GenerationRoomType.VOID) &&
                (relativePos.x == 0 || mazeInfo.maze()[relativePos.x - 1][relativePos.y] == DungeonGenerator.GenerationRoomType.VOID)) {
            if (mazeInfo.maze()[relativePos.x][relativePos.y + 1] == DungeonGenerator.GenerationRoomType.ROOM) return 0;
            return 2;
        }
            if (mazeInfo.maze()[relativePos.x + 1][relativePos.y] == DungeonGenerator.GenerationRoomType.ROOM) return 3;
            return 1;
    }
}
