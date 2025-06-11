package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.event.armor.GameArmorUnequipEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerDropEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerOpenDoorEvent;
import fr.ninesliced.shotcave.api.game.GameState;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.game.PlayerState;
import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.generation.rooms.GenerationRoomType;
import fr.ninesliced.shotcave.api.generation.rooms.IRoom;
import fr.ninesliced.shotcave.api.generation.rooms.RoomType;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.config.PluginConfig;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.EntityManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.WeaponManager;
import fr.ninesliced.shotcave.object.collectible.Collectible;
import fr.ninesliced.shotcave.object.collectible.CollectibleItemStack;
import fr.ninesliced.shotcave.object.weapon.WeaponSlot;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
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
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

public class GamePlayerListener implements Listener {
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null)
            return;

        player.setRespawnLocation(player.getLocation(), true);
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.getDrops().clear();
        event.setDeathMessage(null);

        IGameLivingEntity killer = null;
        if (event.getEntity().getKiller() != null) {
            IGamePlayer killerPlayer = GameManager.getInstance().getGamePlayer(event.getEntity().getKiller());
            if (killerPlayer != null) {
                killer = killerPlayer;
            }
        }

        Location deathLocation = event.getEntity().getLocation();
        gamePlayer.faintPlayer(killer);
        player.spigot().respawn();
        Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> player.teleport(deathLocation), 4);
    }

    @EventHandler
    public void onStarve(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null)
            return;
        event.setFoodLevel(20);
    }

    @EventHandler
    public void onRegen(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null)
            return;
        event.setCancelled(!gamePlayer.getGame().getStructure().canRegen());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableOffhandEvents(PlayerInteractEvent event) {
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(event.getPlayer());
        if (gamePlayer == null)
            return;

        EquipmentSlot hand = event.getHand();

        if (hand != null && hand.equals(EquipmentSlot.OFF_HAND)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void disableIllegalInteractions(PlayerInteractEvent event) {
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(event.getPlayer());
        if (gamePlayer == null || event.getClickedBlock() == null)
            return;

        Material blockType = event.getClickedBlock().getType();
        if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && (
                blockType.equals(Material.CAVE_VINES) || blockType.equals(Material.CAVE_VINES_PLANT) ||
                blockType.equals(Material.BARREL) || blockType.equals(Material.CHEST) || blockType.equals(Material.ENDER_CHEST) ||
                blockType.equals(Material.FURNACE) || blockType.equals(Material.BLAST_FURNACE) || blockType.equals(Material.SMOKER) ||
                blockType.equals(Material.CRAFTING_TABLE) || blockType.equals(Material.ENCHANTING_TABLE) || blockType.equals(Material.ANVIL) ||
                blockType.equals(Material.CHIPPED_ANVIL) || blockType.equals(Material.DAMAGED_ANVIL) || blockType.equals(Material.GRINDSTONE) ||
                blockType.equals(Material.SMITHING_TABLE) || blockType.equals(Material.BREWING_STAND) || blockType.equals(Material.BEACON) ||
                blockType.equals(Material.BELL) || blockType.equals(Material.CAMPFIRE) || blockType.equals(Material.SOUL_CAMPFIRE) ||
                blockType.equals(Material.LOOM) || blockType.equals(Material.COMPOSTER) || blockType.equals(Material.CARTOGRAPHY_TABLE) ||
                blockType.equals(Material.FLETCHING_TABLE) || blockType.equals(Material.STONECUTTER) || blockType.equals(Material.LECTERN) ||
                blockType.equals(Material.JUKEBOX) || blockType.equals(Material.DECORATED_POT)
        )) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableOffHand(PlayerSwapHandItemsEvent event) {
        if (GameManager.getInstance().isGamePlayer(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void disableArmorStandInteractions(PlayerArmorStandManipulateEvent event) {
        if (GameManager.getInstance().isGamePlayer(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void playerDamageGameEnded(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.isCancelled())
            return;

        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null || gamePlayer.getGame().getState().equals(GameState.IN_GAME)) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void gamePlayerJoinEvent(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Load resource pack
        if (PluginConfig.getConfig().isResourcePackEnabled()) {
            String resourcePackUrl = PluginConfig.getConfig().getResourcePackURL();
            player.setResourcePack(resourcePackUrl);
        }

        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null)
            return;
        IGame game = gamePlayer.getGame();
        player.setGameMode(game.getStructure().getGameMode());
        game.getScoreboard().addPlayer(player);
        game.getProgressBossBar().addPlayer(player);

        if (game.getState() == GameState.IN_GAME) {
            game.teleportToLevel(player);
            gamePlayer.killPlayer(null);
        }
    }

    @EventHandler
    public void gamePlayerLeaveEvent(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null)
            return;
        if (gamePlayer.getGame().getState() != GameState.IN_GAME) {
            gamePlayer.getGame().removePlayer(gamePlayer.getPlayer());
            return;
        }

        if (gamePlayer.getState() == PlayerState.SPECTATOR) {
            gamePlayer.getGame().removeSpectator(player);
            return;
        }

//        if (gamePlayer.getState() == PlayerState.FAINTED || gamePlayer.getState() == PlayerState.REVIVING) {
//            gamePlayer.getCorpse().getRunnable().stop();
//        }
        gamePlayer.killPlayer(null);

        gamePlayer.setState(PlayerState.OFFLINE);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void modifyPlayerDrops(PlayerDropItemEvent event) {
        ItemStack itemStack = event.getItemDrop().getItemStack();
        Item item = event.getItemDrop();

        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(event.getPlayer());
        if (gamePlayer == null)
            return;
        if (gamePlayer.isDead()) {
            event.setCancelled(true);
            return;
        }

        IGameEntity gameItem = EntityManager.getInstance().getGameEntity(item, gamePlayer.getGame());

        // SCOTCH
        String collectibleId = "item";
        if (ArmorManager.getInstance().isArmor(item.getItemStack())) {
            collectibleId = "armor";
        }
        Collectible collectible = CollectibleManager.getInstance().getCollectible(collectibleId);
        assert collectible instanceof CollectibleItemStack;
        CollectibleItemStack collectibleItem = (CollectibleItemStack) collectible;
        collectibleItem.markItemAsCollectible(gameItem, 1);
        gamePlayer.getGame().addEntity(gameItem);

        // Dropping weapons
        onWeaponDrop(event, itemStack, gamePlayer);

        // Dropping armor
        onArmorDrop(event, itemStack, gamePlayer);

        // call event
        Bukkit.getPluginManager().callEvent(new GamePlayerDropEvent(gamePlayer, collectible, item));
    }

    private static void onWeaponDrop(PlayerDropItemEvent event, ItemStack itemStack, IGamePlayer gamePlayer) {
        if (itemStack.getType().equals(Material.GRAY_DYE))
            event.setCancelled(true);

        Player player = event.getPlayer();
        if (WeaponManager.getInstance().isWeapon(itemStack)) {
            for (int i = 0; i < gamePlayer.getGame().getStructure().getMaxWeapons(); i++) {
                ItemStack inventoryItem = player.getInventory().getItem(i);
                if (inventoryItem == null || inventoryItem.getType().equals(Material.AIR)) {
                    player.getInventory().setItem(i, WeaponSlot.getItem(i));
                    return;
                }
            }
        }
    }

    private static void onArmorDrop(PlayerDropItemEvent event, ItemStack itemStack, IGamePlayer gamePlayer) {
        Player player = event.getPlayer();
        IArmorObject armor = ArmorManager.getInstance().getArmor(itemStack);
        if (armor == null)
            return;

        GameArmorUnequipEvent unequipEvent = new GameArmorUnequipEvent(armor, gamePlayer);
        Bukkit.getPluginManager().callEvent(unequipEvent);
    }

    @EventHandler
    public void disableItemDurability(PlayerItemDamageEvent event) {
        Player player = event.getPlayer();
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null)
            return;

        IWeaponObject weapon = WeaponManager.getInstance().getWeapon(gamePlayer);
        if (weapon != null)
            event.setCancelled(true);
    }

    @EventHandler
    public void doorOpenEvent(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || !event.getAction().equals(Action.RIGHT_CLICK_BLOCK) || !block.getType().equals(Material.LEVER))
            return;

        Switch leverBlock = (Switch) block.getBlockData();
        Block behindBlock = block.getRelative(leverBlock.getFacing().getOppositeFace());
        if (!behindBlock.getType().equals(Material.CARVED_PUMPKIN)) // CARVED_PUMPKIN is the lock
            return;

        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(event.getPlayer());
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
        IRoom room = level.getRooms()[RoomType.DOOR_OPEN.ordinal()].getFirst();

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
