package fr.ninesliced.shotcave.object.weapon;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.UUID;

public class WeaponObject extends GameObject implements IWeaponObject {
    private final UUID uuid;
    private final IWeapon weapon;
    private final ItemStack item;

    private double damage;
    private double knockback;
    private double attackSpeed;
    private double speed;
    private int cooldown;
    private final ArrayList<Element> elements;
    private final ArrayList<GameEffectParameters> effects;

    private final ContextVariables contextVariables;

    public WeaponObject(IGame game, IWeapon weapon, ItemStack item) {
        super(game);
        this.uuid = UUID.randomUUID();
        this.weapon = weapon;
        this.item = item;
        this.damage = weapon.getDamage();
        this.knockback = weapon.getKnockback();
        this.attackSpeed = weapon.getAttackSpeed();
        this.speed = weapon.getSpeed();
        this.cooldown = weapon.getCooldown();
        this.elements = weapon.getElements();
        this.effects = weapon.getEffects();

        this.contextVariables = new ContextVariables();
        setVariables(contextVariables, "weapon");
    }

    @Override
    public UUID getObjectId() {
        return uuid;
    }

    @Override
    public ContextVariables getContextVariables() {
        return contextVariables;
    }

    @Override
    public void setVariables(ContextVariables contextVariables, String id) {
        contextVariables.setDouble(id + "_knockback", this::getKnockback);
        contextVariables.setDouble(id + "_attackSpeed", this::getAttackSpeed);
        contextVariables.setDouble(id + "_speed", this::getSpeed);
        contextVariables.setDouble(id + "_damage", this::getDamage);
        contextVariables.setInt(id + "_cooldown", this::getCooldown);

        contextVariables.setString(id + "_name", getWeapon().getName());
        contextVariables.setString(id + "_type", getWeapon().getCategory());
    }

    @Override
    public double getKnockback() {
        return knockback;
    }

    @Override
    public double getAttackSpeed() {
        return attackSpeed;
    }

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public double getDamage() {
        return damage;
    }

    @Override
    public int getCooldown() {
        return cooldown;
    }

    @Override
    public ArrayList<Element> getElements() {
        return elements;
    }

    @Override
    public ArrayList<GameEffectParameters> getEffects() {
        return effects;
    }

    public IWeapon getWeapon() {
        return weapon;
    }

    public ItemStack getItem() {
        return item;
    }

    public void setAttackSpeed(double attackSpeed) {
        this.attackSpeed = attackSpeed;
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    public void setDamage(double damage) {
        this.damage = damage;
    }

    public void setKnockback(double knockback) {
        this.knockback = knockback;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public void addElement(Element element) {
        this.elements.add(element);
    }

    public void addEffect(GameEffectParameters effect) {
        this.effects.add(effect);
    }

    public void removeElement(Element element) {
        this.elements.remove(element);
    }

    public void removeEffect(GameEffectParameters effect) {
        this.effects.remove(effect);
    }

    @Override
    public void onMeleeAttack(@NotNull IGameEntity attacker, @Nullable IGameLivingEntity victim, double damage) {
        weapon.onMeleeAttack(attacker, victim, damage);
    }

    @Override
    public double computeExtraDamage(IGameEntity attacker) {
        return weapon.computeExtraDamage(attacker);
    }

    @Override
    public void hit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {
        weapon.hit(damager, victim, hitLocation);
    }

    @Override
    public void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {
        weapon.onHit(damager, victim, hitLocation);
    }
}
