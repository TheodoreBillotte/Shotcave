package fr.theobosse.shotcave.game;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.event.player.GamePlayerDeathEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerFaintEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerReviveEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.PlayerState;
import fr.theobosse.shotcave.api.game.death.ICorpse;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.exception.CannotWearArmorException;
import fr.theobosse.shotcave.exception.NotAGameEntityException;
import fr.theobosse.shotcave.game.death.Corpse;
import fr.theobosse.shotcave.game.death.CorpseSummoner;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.object.armor.ArmorSlot;
import fr.theobosse.shotcave.object.entity.GameAlly;
import fr.theobosse.shotcave.tool.EntityUtil;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;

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
            return Bukkit.getPlayer(this.player.getUniqueId());
        return null;
    }

    public ICorpse getCorpse() {
        return corpse;
    }

    public String getName() {
        return player.getName();
    }

    public static boolean isPlayerGhost(Entity entity) {
        if (!(entity instanceof Player player))
            return false;
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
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
            this.game.broadcast(Text.format("game.player-fainted", player.getDisplayName(), CorpseSummoner.DEF_FAINT_TIME_MILLIS / 1000));
        enableGhostMode();

        Bukkit.getPluginManager().callEvent(new GamePlayerFaintEvent(this, this.corpse));
    }


    public double calculateDamageApplied(double damage, double points, double toughness, int resistance, int epf) {
        double withArmorAndToughness = damage * (1 - Math.min(20, Math.max(points / 5, points - damage / (2 + toughness / 4))) / 25);
        double withResistance = withArmorAndToughness * (1 - (resistance * 0.2));
        return withResistance * (1 - (Math.min(20.0, epf) / 25));
    }

    @Override
    protected void finalApplyDamage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation, IWeapon weapon, boolean isBonusDamage) {
        Player player = getPlayer();
        if (player == null) return;

        // Thanks to https://www.spigotmc.org/threads/tutorial-calculating-damage-taken-by-a-player-manually.424680/
        double points = ArmorManager.getTotalDefense(this);
        double toughness = ArmorManager.getTotalDefenseToughness(this);
        PotionEffect effect = player.getPotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
        int resistance = effect == null ? 0 : effect.getAmplifier();
        int epf = GameUtil.getEPF(player.getInventory());

        amount = calculateDamageApplied(amount, points, toughness, resistance, epf);

        super.finalApplyDamage(attacker, amount, reason, damageLocation, weapon, isBonusDamage);
    }

    public void killPlayer() {
        Player player = getPlayer();
        if (player == null) return;
        this.setState(PlayerState.DEAD);
        if (this.corpse != null)
            this.corpse.getRunnable().stop();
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

    @Override
    public boolean isDead() {
        return this.state == PlayerState.DEAD;
    }

//    public static boolean isAttackable(Player player) {
//        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
//        if (gamePlayer == null)
//            return player.getGameMode().equals(GameMode.ADVENTURE) || player.getGameMode().equals(GameMode.SURVIVAL);
//
//        return gamePlayer.isAlive();
//    }

    @Override
    public void init() {
        this.data.setStringArray("effects", new ArrayList<>());

        this.reset();
    }

    @Override
    public void reset() {
        Player player = getPlayer();
        if (player == null) return;

        this.state = PlayerState.ALIVE;

        disableGhostMode();
        player.setFoodLevel(20);
        player.setSaturation(20);
        player.setWalkSpeed(0.2f);
        player.setInvisible(false);
        player.setGlowing(this.game.structure.hasPlayerGlowing());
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
        this.game.forAllTotalGamePlayers(gamePlayer -> {
            Player onlinePlayer = gamePlayer.getPlayer();
            if (onlinePlayer == null)
                return;
            onlinePlayer.hidePlayer(Shotcave.instance, player);
        });
    }

    public void showToAllPlayers() {
        Player player = getPlayer();
        if (player == null) return;

        this.game.forAllTotalGamePlayers(gamePlayer -> {
            Player onlinePlayer = gamePlayer.getPlayer();
            if (onlinePlayer == null)
                return;
            onlinePlayer.showPlayer(Shotcave.instance, player);
        });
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

    @Override
    public EntityEquipment getEquipment() {
        Player player = getPlayer();
        if (player == null) return null;
        return player.getEquipment();
    }

    @Override
    public boolean giveItem(ItemStack itemStack) {
        if (WeaponConfigManager.isWeaponStatic(itemStack))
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

        ItemStack oldArmor = this.getArmor(armor.getSlot());
        if (oldArmor != null)
            oldArmor = oldArmor.clone();
        this.setArmor(armor.getSlot(), itemStack);

        return oldArmor;
    }

    public void setArmor(ArmorSlot slot, ItemStack itemStack) throws CannotWearArmorException {
        EntityEquipment equipment = getEquipment();
        if (equipment == null) return;
        switch (slot) {
            case HELMET -> equipment.setHelmet(itemStack);
            case CHESTPLATE -> equipment.setChestplate(itemStack);
            case LEGGINGS -> equipment.setLeggings(itemStack);
            case BOOTS -> equipment.setBoots(itemStack);
            default -> throw new CannotWearArmorException("Cannot wear armor of type '" + itemStack.getType());
        }
    }

    @Nullable
    public ItemStack getArmor(ArmorSlot slot) {
        EntityEquipment equipment = getEquipment();
        if (equipment == null) return null;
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
        player.setHealth(new GameMath().clamp(health, 0, getMaxHealth()));
    }

    @Override
    public double getSpeed() {
        Player player = getPlayer();
        if (player == null) return -1;
        return player.getWalkSpeed();
    }
}
