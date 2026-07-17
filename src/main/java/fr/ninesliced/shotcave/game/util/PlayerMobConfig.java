package fr.ninesliced.shotcave.game.util;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.module.IGameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.tool.EntityUtil;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PlayerMobConfig implements IMobConfig {
    private Player player;
    private final IGamePlayer gamePlayer;

    public PlayerMobConfig(Player player, IGamePlayer gamePlayer) {
        this.player = player;
        this.gamePlayer = gamePlayer;
    }

    public void rebindPlayer(Player player) {
        this.player = player;
    }

    @Override
    public String getId() {
        return "player";
    }

    @Override
    public String getName() {
        return player.getName();
    }

    @Override
    public String getPassengerId() {
        return null;
    }

    @Override
    public double getSpeed() {
        return player.getWalkSpeed();
    }

    @Override
    public double getMaxHealth() {
        return EntityUtil.getMaxHeath(player);
    }

    @Override
    public double getKnockback() {
        return 0;
    }

    @Override
    public double getRange() {
        return 0;
    }

    @Override
    public double getHeadSize() {
        return .5;
    }

    @Override
    public int getDamage() {
        return 1;
    }

    @Override
    public boolean isEnemy() {
        return false;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    public boolean isHeadshottable() {
        return false;
    }

    @Override
    public boolean isInvisible() {
        return player.isInvisible();
    }

    @Override
    public boolean requiresHeadshot() {
        return false;
    }

    @Override
    public boolean isShowHP() {
        return false;
    }

    @Override
    public boolean isInvulnerable() {
        return player.isInvulnerable();
    }

    @Override
    public boolean isSilent() {
        return false;
    }

    @Override
    public boolean isShowHPAfterDamage() {
        return false;
    }

    @Override
    public boolean canDrown() {
        return true;
    }

    @Override
    public List<String> getElements() {
        return new ArrayList<>();
    }

    @Override
    public String getEntityType() {
        return EntityType.PLAYER.name();
    }

    @Override
    public ILootTableContainer getLootTable() {
        return null;
    }

    @Override
    public IGameConfigurableEntity spawn(Location loc, IGame game) {
        return null;
    }

    @Override
    public IGameConfigurableEntity spawn(Location loc, IGame game, boolean isImportant) {
        return null;
    }

    @Override
    public IGameConfigurableEntity spawn(Location loc, IGame game, IGameEntity summoner) {
        return null;
    }

    @Override
    public IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, IGameEntity summoner) {
        return null;
    }

    @Override
    public IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, IGameEntity summoner, boolean isImportant) {
        return null;
    }

    @Override
    public ConfigurationSection getSection() {
        return null;
    }

    @Override
    public boolean isKillOnPassengerDeath() {
        return false;
    }

    @Override
    public ItemStack getIcon() {
        return null;
    }

    @Override
    public void addModule(IGameAction module) {}

    @Override
    public void loadModules() {}

    @Override
    public void loadModule(Class<? extends IGameAction> clazz) {}

    @Override
    public boolean hasModule(Class<? extends IGameAction> clazz) {
        return false;
    }

    @Override
    public <T extends IGameAction> List<T> getModules(Class<T> clazz) {
        return List.of();
    }

    @Override
    public <T extends IUpdateModule> List<T> getUpdateModules(Class<T> clazz) {
        return List.of();
    }

    @Override
    public void actions(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {}

    @Override
    public List<IGameAction> getModules() {
        return List.of();
    }

    @Override
    public List<IUpdateModule> getUpdateModules() {
        return List.of();
    }
}
