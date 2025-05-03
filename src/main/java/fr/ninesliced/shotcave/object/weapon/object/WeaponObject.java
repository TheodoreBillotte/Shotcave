package fr.ninesliced.shotcave.object.weapon.object;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.object.weapon.config.Weapon;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.tool.ItemLore;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.UUID;
import java.util.function.Predicate;

public abstract class WeaponObject extends GameObject implements IWeaponObject {
    private final UUID uuid;
    private final IWeapon weapon;
    private final ItemStack item;
    private final ItemLore itemLore;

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
        this.itemLore = weapon.getItemLore();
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
        contextVariables.setDouble(id + "_knockback", this::getKnockback, this::setKnockback);
        contextVariables.setDouble(id + "_attackSpeed", this::getAttackSpeed, this::setAttackSpeed);
        contextVariables.setDouble(id + "_speed", this::getSpeed, this::setSpeed);
        contextVariables.setDouble(id + "_damage", this::getDamage, this::setDamage);
        contextVariables.setInt(id + "_cooldown", this::getCooldown, this::setCooldown);

        contextVariables.setString(id + "_name", getWeapon().getName());
        contextVariables.setString(id + "_type", getWeapon().getCategory());
    }

    @Override
    public void onMeleeAttack(@NotNull IGameEntity damager, @Nullable IGameLivingEntity victim, double damage) {
        Entity livingEntity = damager.getEntity();

        if (damager instanceof IGamePlayer playerDamager) {
            Player player = playerDamager.getPlayer();
            if (player == null)
                return;

            ItemStack itemStack = player.getInventory().getItemInMainHand();
            if (player.getCooldown(itemStack.getType()) > 0)
                return;

            double attackSpeed = ArmorManager.getInstance().getAttackSpeedIncrease(playerDamager);
            player.setCooldown(itemStack.getType(), (int) Math.max(getMeleeCooldown() * (1 - attackSpeed / 100), 0));
        }

        Location damageLocation = GameUtil.raytraceDamageLocation(damager, victim);
        DamageReason damageReason = this.weapon.getMeleeDamageReason();

        damage = this.computeExtraDamage(damager);

//        ExtraDamageInfo damageInfo = victimGameLivEnt.computeExtraDamage(damager, damage, damageReason, damageLocation);
//        damage = damageInfo.amount();

        if (victim == null)
            return;

        victim.damage(damager, damage, damageReason, damageLocation, this);//, damageInfo.isBonusDamage());
        this.onMeleeHit(damager, victim, null);
    }

    public Predicate<Entity> getHitCondition(IGameEntity attacker) {
        return (victim) -> {
            if (victim == attacker.getEntity())
                return false;

            if (victim instanceof Player p) {
                IGamePlayer player = GameManager.getInstance().getGamePlayer(p);
                if (player == null)
                    return false;
                return !(attacker instanceof IGamePlayer) && player.isAlive();
            }

            if (victim instanceof Projectile)
                return true;

            IGameLivingEntity livingVictim = GameManager.getInstance().getGameLivingEntity(victim);
            if (livingVictim == null)
                return false;

            return livingVictim.isDamageInteractionLegal(attacker);
        };
    }

    public double computeExtraDamage(IGameEntity attacker) {
        // Armor boost
        double armorDamageBoost = attacker instanceof IGameLivingEntity living ? weapon.getArmorDamageBoost(living) : 1;
        return getDamage() * armorDamageBoost;
    }

    public void hit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {
        double damageVal = this.computeExtraDamage(damager);
        victim.damage(damager, damageVal, DamageReason.RAYCAST, hitLocation, this);

        this.onHit(damager, victim, hitLocation);
    }

    public void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {

    }

    public void onMeleeHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {

    }

    protected void applyEffectsToVictim(IGameEntity damager, IGameLivingEntity victim) {
        if (victim == null)
            return;

        double durationBonus = damager instanceof IGameLivingEntity living ? ArmorManager.getInstance().getEffectDurationBonus(living) : 1;
        for (GameEffectParameters effectParam: this.effects) {
            double duration = effectParam.durationTicks() * durationBonus;
            victim.applyEffect(effectParam, (int) duration);
        }
    }

    protected void applyElementInteractions(IGameEntity attacker, IGameLivingEntity victim) {
        if (victim == null) return;

        victim.forAllTotalElements((victimElement) -> {
            for (Element myElement : this.getElements()) {
                ChemistryManager.getInstance().applyReaction(victim, victimElement, myElement);
            }
        });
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

    protected NamespacedKey getKey(String key) {
        return new NamespacedKey(Shotcave.instance, key);
    }

    public void setAttackSpeed(double attackSpeed) {
        this.attackSpeed = attackSpeed;

        ItemStack item = this.getItem();
        ItemMeta meta = item.getItemMeta();

        if (meta == null)
            return;

        meta.removeAttributeModifier(Attribute.ATTACK_SPEED);
        meta.addAttributeModifier(Attribute.ATTACK_SPEED, new AttributeModifier(
                getKey("attack_speed"), this.getAttackSpeed(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HAND
        ));
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    public void setDamage(double damage) {
        this.damage = damage;
    }

    public void setKnockback(double knockback) {
        this.knockback = knockback;

        ItemStack item = this.getItem();
        ItemMeta meta = item.getItemMeta();

        if (meta == null)
            return;

        meta.removeAttributeModifier(Attribute.ATTACK_KNOCKBACK);
        meta.addAttributeModifier(Attribute.ATTACK_KNOCKBACK, new AttributeModifier(
                getKey("knockback"), this.getKnockback(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HAND
        ));
    }

    public void setSpeed(double speed) {
        this.speed = speed;

        ItemStack item = this.getItem();
        ItemMeta meta = item.getItemMeta();

        if (meta == null)
            return;

        meta.removeAttributeModifier(Attribute.MOVEMENT_SPEED);
        meta.addAttributeModifier(Attribute.MOVEMENT_SPEED, new AttributeModifier(
                getKey("speed"), this.getSpeed(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HAND
        ));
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

    public int getMeleeCooldown() {
        return Weapon.DEFAULT_MELEE_COOLDOWN;
    }

    public ItemLore getItemLore() {
        return itemLore;
    }
}
