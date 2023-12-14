package fr.theobosse.shotcave.event;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.event.player.GamePlayerDropEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerOpenDoorEvent;
import fr.theobosse.shotcave.api.game.GameState;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.game.PlayerState;
import fr.theobosse.shotcave.api.generation.MazeInfo;
import fr.theobosse.shotcave.api.generation.rooms.GenerationRoomType;
import fr.theobosse.shotcave.api.generation.rooms.IRoom;
import fr.theobosse.shotcave.api.generation.rooms.RoomType;
import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.config.GameConfig;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.collectible.Collectible;
import fr.theobosse.shotcave.object.collectible.CollectibleItem;
import fr.theobosse.shotcave.object.weapon.WeaponSlot;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Switch;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

public class GamePlayerEvent implements Listener {
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        if (gamePlayer == null)
            return;

        player.setBedSpawnLocation(player.getLocation(), true);
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.getDrops().clear();
        event.setDeathMessage(null);

        Location deathLocation = event.getEntity().getLocation();
        gamePlayer.faintPlayer();
        player.spigot().respawn();
        Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> player.teleport(deathLocation), 4);
    }

    @EventHandler
    public void onStarve(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        if (gamePlayer == null)
            return;
        event.setFoodLevel(20);
    }

    @EventHandler
    public void onRegen(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        if (gamePlayer == null)
            return;
        event.setCancelled(!gamePlayer.getGame().getStructure().canRegen());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteractWorld(PlayerInteractEvent event) {
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(event.getPlayer());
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
        if (ShotcaveGameManager.isGamePlayerStatic(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler
    public void disableArmorStandInteractions(PlayerArmorStandManipulateEvent event) {
        if (ShotcaveGameManager.isGamePlayerStatic(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler
    public void inventoryWeaponMoveEvent(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;
        int slot = event.getSlot();
        int hotbarSlot = event.getHotbarButton();
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);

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

    @EventHandler(priority = EventPriority.LOWEST)
    public void playerDamageGameEnded(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.isCancelled())
            return;

        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        if (gamePlayer == null || gamePlayer.getGame().getState().equals(GameState.IN_GAME)) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void gamePlayerJoinEvent(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Load resource pack
        String resourcePackUrl = GameConfig.getConfig().getResourcePack();
        player.setResourcePack(resourcePackUrl);

        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        if (gamePlayer == null)
            return;
        IGame game = gamePlayer.getGame();
        player.setGameMode(GameMode.ADVENTURE);
        game.getScoreboard().addPlayer(player);
        game.getProgressBossBar().addPlayer(player);

        if (game.getState() == GameState.IN_GAME) {
            game.teleportToLevel(player);
            gamePlayer.killPlayer();
        }
    }

    @EventHandler
    public void gamePlayerLeaveEvent(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        if (gamePlayer == null)
            return;
        if (gamePlayer.getGame().getState() != GameState.IN_GAME)
            return;

        if (gamePlayer.getState() == PlayerState.SPECTATOR) {
            gamePlayer.getGame().removeSpectator(player);
            return;
        }

//        if (gamePlayer.getState() == PlayerState.FAINTED || gamePlayer.getState() == PlayerState.REVIVING) {
//            gamePlayer.getCorpse().getRunnable().stop();
//        }
        gamePlayer.killPlayer();

        gamePlayer.setState(PlayerState.OFFLINE);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void modifyPlayerDrops(PlayerDropItemEvent event) {
        ItemStack itemStack = event.getItemDrop().getItemStack();
        Item item = event.getItemDrop();

        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(event.getPlayer());
        if (gamePlayer == null)
            return;
        if (gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }

        Collectible collectible = CollectibleManager.getCollectible("item");
        assert collectible instanceof CollectibleItem;
        CollectibleItem collectibleItem = (CollectibleItem) collectible;
        collectibleItem.markItemAsCollectible(item, 1);

        gamePlayer.getGame().getEntities().add(item);

        // Dropping weapons
        onWeaponDrop(event, itemStack, gamePlayer);

        // call event
        Bukkit.getPluginManager().callEvent(new GamePlayerDropEvent(gamePlayer, collectible, item));
    }

    private static void onWeaponDrop(PlayerDropItemEvent event, ItemStack itemStack, IGamePlayer gamePlayer) {
        if (itemStack.getType().equals(Material.GRAY_DYE))
            event.setCancelled(true);

        Player player = event.getPlayer();
        if (WeaponConfigManager.isWeaponStatic(itemStack)) {
            for (int i = 0; i < gamePlayer.getGame().getStructure().getMaxWeapons(); i++) {
                ItemStack inventoryItem = player.getInventory().getItem(i);
                if (inventoryItem == null || inventoryItem.getType().equals(Material.AIR)) {
                    player.getInventory().setItem(i, WeaponSlot.getItem(i));
                    return;
                }
            }
        }
    }

    @EventHandler
    public void disableItemDurability(PlayerItemDamageEvent event) {
        IWeapon weapon = WeaponConfigManager.getWeaponStatic(event.getPlayer());
        if (weapon != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void doorOpenEvent(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || !event.getAction().equals(Action.RIGHT_CLICK_BLOCK) || !block.getType().equals(Material.LEVER))
            return;

        Switch leverBlock = (Switch) block.getBlockData();
        Block behindBlock = block.getRelative(leverBlock.getFacing().getOppositeFace());
        if (!behindBlock.getType().equals(Material.CARVED_PUMPKIN)) // PUMPKIN is the lock
            return;

        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(event.getPlayer());
        if (gamePlayer == null) return;

        IGame game = gamePlayer.getGame();
        if (game == null) return;

        MazeInfo mazeInfo = game.getGenerationInfos().get(game.getCurrentLevel());
        Location dungeonLoc = game.getDungeonSpawn().clone();
        if (mazeInfo == null) return;

        Vector2i relativePos = new Vector2i((block.getX() - dungeonLoc.getBlockX()) / 4, (block.getZ() - dungeonLoc.getBlockZ()) / 4);
        if (relativePos.x < 0 || relativePos.y < 0 || relativePos.x >= mazeInfo.maze().length || relativePos.y >= mazeInfo.maze().length ||
                mazeInfo.maze()[relativePos.y][relativePos.x] != GenerationRoomType.DOOR)
            return;

        ILevel level = game.getStructure().getLevels().get(game.getCurrentLevel());
        MazeInfo info = game.getGenerationInfos().get(game.getCurrentLevel());
        IRoom room = level.getRooms()[RoomType.DOOR_OPEN.ordinal()].get(0);

        int rotation = getRotation(relativePos, mazeInfo);
        dungeonLoc.setY(info.entrance().y);
        level.getGenerator().spawnRoom(game, room, rotation, dungeonLoc, relativePos.x, relativePos.y);
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_IRON_DOOR_OPEN, 1, 1);
        Bukkit.getScheduler().runTask(Shotcave.instance, () -> block.setType(Material.AIR));

        // call event
        Bukkit.getPluginManager().callEvent(new GamePlayerOpenDoorEvent(gamePlayer));
    }

    private static int getRotation(Vector2i relativePos, MazeInfo mazeInfo) {
        GenerationRoomType[][] maze = mazeInfo.maze();
        int i = relativePos.x;
        int j = relativePos.y;

        if (j < maze.length - 1 && maze[j + 1][i] == GenerationRoomType.ROOM)
            return 0;
        if (j > 0 && maze[j - 1][i] == GenerationRoomType.ROOM)
            return 2;
        if (i < maze.length - 1 && maze[j][i + 1] == GenerationRoomType.ROOM)
            return 3;
        return 1;
    }
}
