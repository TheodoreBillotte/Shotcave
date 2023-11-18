package fr.theobosse.shotcave.game;

import com.mojang.datafixers.types.Func;
import fr.theobosse.shotcave.ArmorManager;
import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerDeathEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerFaintEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerReviveEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.PlayerState;
import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.exceptions.CannotWearArmorException;
import fr.theobosse.shotcave.exceptions.NotAGameEntityException;
import fr.theobosse.shotcave.game.death.Corpse;
import fr.theobosse.shotcave.game.death.CorpseSummoner;
import fr.theobosse.shotcave.objects.armor.Armor;
import fr.theobosse.shotcave.objects.armor.ArmorSlot;
import fr.theobosse.shotcave.objects.entities.GameAlly;
import fr.theobosse.shotcave.tools.EntityUtil;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public class GamePlayer extends GameAlly implements IGamePlayer {

    private final OfflinePlayer player;
    private final Game game;
    private PlayerState state;
    private Corpse corpse;
    private boolean isGhost;

    public GamePlayer(Player player, Game game) throws NotAGameEntityException {
        super(player, game);

        this.player = player;
        this.game = game;
        this.state = PlayerState.ALIVE;
        this.corpse = null;
    }

    public IGame getGame() {
        return game;
    }

    public OfflinePlayer getOfflinePlayer() {
        return player;
    }

    public @Nullable Player getPlayer() {
        if (this.player.isOnline())
            return this.player.getPlayer();
        return null;
    }

    public Corpse getCorpse() {
        return corpse;
    }

    public String getName() {
        return player.getName();
    }

    public static boolean isPlayerGhost(Entity entity) {
        if (!(entity instanceof Player player))
            return false;
        IGamePlayer gamePlayer = GameManager.getGamePlayer(player);
        return gamePlayer != null && gamePlayer.isGhost();
    }

    public void setGhost(boolean ghost) {
        isGhost = ghost;
    }

    public void setState(PlayerState state) {
        this.state = state;
    }

    public void faintPlayer() {
        Player player = getPlayer();
        if (player == null) return;
        this.state = PlayerState.FAINTED;
        this.corpse = CorpseSummoner.onFaint(this);

        if (this.game.getPlayers().size() > 1)
            this.game.broadcast(Text.format("game.player-fainted", player.getDisplayName(), CorpseSummoner.FAINT_TIME_MILLIS / 1000));
        enableGhostMode();

        Bukkit.getPluginManager().callEvent(new GamePlayerFaintEvent(this, this.corpse));
    }

    public void killPlayer() {
        Player player = getPlayer();
        if (player == null) return;
        this.state = PlayerState.DEAD;
        this.corpse = null;

        enableGhostMode();
        player.hidePlayer(Shotcave.instance, player);

        Bukkit.getPluginManager().callEvent(new GamePlayerDeathEvent(this));
    }

    public void revive(@Nullable IGamePlayer reviver, Location reviveLocation) {
        revive(reviver, reviveLocation, 2.0);
    }

    public void revive(@Nullable IGamePlayer reviver, Location reviveLocation, double reviveHealth) {
        this.state = PlayerState.ALIVE;

        Player player = getPlayer();
        if (player == null) {
            LoggerUtil.warning("GamePlayer.revive: attempt to revive offline player");
            return;
        }

        Player reviverPlayer = reviver == null ? null : reviver.getPlayer();

        player.setHealth(reviveHealth);
        if (reviverPlayer != null) {
            game.broadcast(Text.format("game.player-revived", player.getName(), reviver.getName()));
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 20 * 10, 4, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 20 * 3, 4, false, false));
            reviverPlayer.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 5, 1, false, false));
        }

        if (this.corpse != null) {
            player.getInventory().setContents(this.corpse.getInventory());
            this.corpse.getRunnable().stop();
            this.corpse = null;
        }

        disableGhostMode();
        reset();
        player.teleport(reviveLocation);

        Bukkit.getPluginManager().callEvent(new GamePlayerReviveEvent(this, reviver));
    }

    public void refillHealth() {
        Player player = getPlayer();
        if (player == null) return;
        player.setHealth(EntityUtil.getMaxHeath(player));
    }

    @Override
    public boolean isAlive() {
        return this.state == PlayerState.ALIVE;
    }

    public static boolean isAttackable(Player player) {
        IGamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return player.getGameMode().equals(GameMode.ADVENTURE) || player.getGameMode().equals(GameMode.SURVIVAL);

        return gamePlayer.isAlive();
    }

    public void reset() {
        Player player = getPlayer();
        if (player == null) return;

        this.state = PlayerState.ALIVE;

        disableGhostMode();
        player.setFoodLevel(20);
        player.setSaturation(20);
        player.setWalkSpeed(0.2f);
        player.setInvisible(false);
        player.setGlowing(false);
        player.setFireTicks(0);
        if (player.getGameMode() == GameMode.ADVENTURE) {
            player.setAllowFlight(false);
            player.setFlying(false);
        }

        for (PotionEffect effect : player.getActivePotionEffects())
            player.removePotionEffect(effect.getType());
        isGhost = false;
    }

    public void enableGhostMode() {
        Player player = getPlayer();
        if (player == null) return;
        player.setInvisible(true);
        player.setGlowing(false);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setCollidable(false);
        player.setInvulnerable(true);

        hideToAllPlayers();

        isGhost = true;

        Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> {
            for (Entity entity : player.getWorld().getEntities()) {
                if (entity instanceof Mob mob && mob.getTarget() != null && mob.getTarget().getUniqueId() == player.getUniqueId())
                    mob.setTarget(null);
            }
        }, 3);
    }

    public void disableGhostMode() {
        Player player = getPlayer();
        if (player == null) return;
        player.setInvisible(false);
        player.setGlowing(true);
        if (player.getGameMode() == GameMode.ADVENTURE) {
            player.setAllowFlight(false);
            player.setFlying(false);
        }
        player.setCollidable(true);
        player.setInvulnerable(false);

        showToAllPlayers();
        isGhost = false;
    }

    public void hideToAllPlayers() {
        Player player = getPlayer();
        if (player == null) return;
        for (Player onlinePlayer : Bukkit.getOnlinePlayers())
            onlinePlayer.hidePlayer(Shotcave.instance, player);
    }

    public void showToAllPlayers() {
        Player player = getPlayer();
        if (player == null) return;
        for (Player onlinePlayer : Bukkit.getOnlinePlayers())
            onlinePlayer.showPlayer(Shotcave.instance, player);
    }

    public boolean isGhost() {
        return this.isGhost;
    }

    public PlayerState getState() {
        return this.state;
    }

    public boolean giveWeapon(ItemStack itemStack) {
        int maxWeapons = this.getGame().getStructure().getMaxWeapons();
        Player player = this.getPlayer();
        if (player == null)
            return false;

        for (int i = 0; i < maxWeapons; i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item == null || item.getType().equals(Material.GRAY_DYE)) {
                player.getInventory().setItem(i, itemStack);
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 1);
                return true;
            }
        }

        return false;
    }

    @Override
    public void updateName() {

    }


    public boolean giveItem(ItemStack itemStack) {
        if (WeaponConfigManager.isWeapon(itemStack))
            return this.giveWeapon(itemStack);

        Player player = this.getPlayer();
        if (player == null || !this.isAlive())
            return false;

        HashMap<Integer, ItemStack> result = player.getInventory().addItem(itemStack);
        return result.isEmpty();
    }

    @Override
    public ItemStack swapArmor(ItemStack itemStack) throws CannotWearArmorException {
        Armor armor = ArmorManager.getArmor(itemStack);
        if (armor == null) {
            throw new CannotWearArmorException("Invalid armor");
        }

        return swapArmor(itemStack, armor);
    }

    @Override
    public ItemStack swapArmor(ItemStack itemStack, @NotNull Armor armor) throws CannotWearArmorException {
        Player player = getPlayer();
        if (player == null)
            throw new CannotWearArmorException("Invalid player");

        EntityEquipment equipment = player.getEquipment();
        if (equipment == null)
            throw new CannotWearArmorException("Equipment is null");

        ItemStack oldArmor = getArmor(armor.getSlot(), equipment);
        setArmor(armor.getSlot(), equipment, itemStack);

        LoggerUtil.broadcast("equipment " + oldArmor);
        return oldArmor;
    };

    public void setArmor(ArmorSlot slot, EntityEquipment equipment, ItemStack itemStack) throws CannotWearArmorException {
        switch (slot) {
            case HELMET -> equipment.setHelmet(itemStack);
            case CHESTPLATE -> equipment.setChestplate(itemStack);
            case LEGGINGS -> equipment.setLeggings(itemStack);
            case BOOTS -> equipment.setBoots(itemStack);
            default -> throw new CannotWearArmorException("Cannot wear armor of type '" + itemStack.getType());
        }
    }

    @Nullable
    public ItemStack getArmor(ArmorSlot slot, EntityEquipment equipment) {
        return switch (slot) {
            case HELMET -> equipment.getHelmet();
            case CHESTPLATE -> equipment.getChestplate();
            case LEGGINGS -> equipment.getLeggings();
            case BOOTS -> equipment.getBoots();
            default -> null;
        };
    }

    @Override
    public double getHealth() {
        Player player = getPlayer();
        if (player == null) return -1;
        return player.getHealth();
    }

    @Override
    public double getMaxHealth() {
        Player player = getPlayer();
        if (player == null) return -1;
        return EntityUtil.getMaxHeath(player);
    }

    @Override
    public void setHealth(double health) {
        Player player = getPlayer();
        if (player == null) return;
        GameMode gameMode = player.getGameMode();
        if (gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR) return;
        player.setHealth(health);
    }

    @Override
    public double getSpeed() {
        Player player = getPlayer();
        if (player == null) return -1;
        return player.getWalkSpeed();
    }
}
