package fr.ninesliced.shotcave.object.entity;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffect;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamageGameLivingEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.event.player.GamePlayerDamageGameEntityEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerDamagedByGameLivingEntityEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerKillGameLivingEntityEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.object.ExtraDamageInfo;
import fr.ninesliced.shotcave.api.object.IArmor;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.exception.NotAGameEntityException;
import fr.ninesliced.shotcave.exception.NotAGameLivingEntityException;
import fr.ninesliced.shotcave.game.GamePlayer;
import fr.ninesliced.shotcave.game.chemistry.effect.GameEffectInstance;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.object.armor.Armor;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.FloatingDisplay;
import fr.ninesliced.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.*;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;

import static fr.ninesliced.shotcave.config.MobConfig.HEADSHOT_MULTIPLIER;

public class GameLivingEntity extends GameConfigurableEntity implements IGameLivingEntity {
    private final LivingEntity livingEntity;

    protected double health = 0;
    protected double maxHealth = 0;
    protected double damage = 0;
    protected double speed = 0;
    protected double knockback = 0;
    protected double range = 0;
    protected double kbResistance = 0;
    protected double scale = 0;
    protected double stepHeight = 0;
    protected double gravity = 0;
    protected double jumpStrength = 0;
    protected double burningTime = 0;

    protected ArrayList<Element> elements = new ArrayList<>();
    protected LootTableContainer lootTable = null;

    protected boolean showHealth = false;
    private ArrayList<GameEffectInstance> effects = new ArrayList<>();

    public GameLivingEntity(Entity entity) throws NotAGameEntityException {
        super(entity);

        if (!(entity instanceof LivingEntity livingEntity))
            throw new NotAGameLivingEntityException("Entity " + entity.getName() + " (" + entity.getType() + ") is not a living entity");
        if (mobConfig.getMaxHealth() == -1)
            throw new NotAGameLivingEntityException("Mob hp property is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");
        this.livingEntity = livingEntity;
        initVariables();
    }

    public GameLivingEntity(Entity entity, IGame game) throws NotAGameEntityException {
        super(entity, game);

        if (!(entity instanceof LivingEntity livingEntity))
            throw new NotAGameLivingEntityException("Entity " + entity.getName() + " (" + entity.getType() + ") is not a living entity");
        if (mobConfig.getMaxHealth() == -1)
            throw new NotAGameLivingEntityException("Mob hp property is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");
        this.livingEntity = livingEntity;
        initVariables();
    }

    private void initVariables() {
        contextVariables.setValue("entity_health", () -> String.valueOf(this.getHealth()));
        contextVariables.setValue("entity_max_health", () -> String.valueOf(this.getMaxHealth()));
        contextVariables.setValue("entity_damage", () -> String.valueOf(this.getDamage()));
        contextVariables.setValue("entity_speed", () -> String.valueOf(this.getSpeed()));
        contextVariables.setValue("entity_knockback", () -> String.valueOf(this.getKnockback()));
        contextVariables.setValue("entity_range", () -> String.valueOf(range));
        contextVariables.setValue("entity_show_health", () -> String.valueOf(this.isShowHealth()));
        contextVariables.setValue("entity_elements", () -> String.join(",", this.getElements().stream().map(Element::getName).toList()));
    }

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public double getMaxHealth() {
        return maxHealth;
    }

    @Override
    public double getKnockback() {
        return knockback;
    }

    @Override
    public double getKnockbackResistance() {
        return kbResistance;
    }

    @Override
    public double getScale() {
        return scale;
    }

    @Override
    public double getStepHeight() {
        return stepHeight;
    }

    @Override
    public double getGravity() {
        return gravity;
    }

    @Override
    public double getJumpStrength() {
        return jumpStrength;
    }

    @Override
    public double getBurningTime() {
        return burningTime;
    }

    @Override
    public boolean isShowHealth() {
        return showHealth;
    }

    @Override
    public boolean isDamageInteractionLegal(@Nullable IGameEntity attacker) {
        return isDamageInteractionLegal(attacker, null);
    }

    @Override
    public boolean isDamageInteractionLegal(@Nullable IGameEntity attacker, @Nullable Location hitLocation) {
        if (attacker == null)
            return true;

        if (!(entity instanceof Damageable || entity instanceof Projectile) || isDead() || !(attacker instanceof IGameConfigurableEntity gameAttacker))
            return false;

        if (hitLocation != null) {
            if (mobConfig.requiresHeadshot() && !checkHeadshot(hitLocation))
                return false;
        }

        DataContainer dataContainer = new DataContainer(attacker.getEntity());
        if (!dataContainer.getBoolean("can-damage", true))
            return false;

        return gameAttacker.isAlly() != isAlly();
    }

    @Override
    public ILootTableContainer getLootTableManager() {
        return mobConfig.getLootTable();
    }

    @Override
    public void setBaseSpeed() {
        setSpeed(mobConfig.getSpeed());
    }

    @Override
    public void setSpeed(double speed) {
        if (!(entity instanceof Attributable mob))
            return;

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.MOVEMENT_SPEED);
        if (attribute != null)
            attribute.setBaseValue(speed * 0.2);
        else
            LoggerUtil.warning("Enemy.setBaseSpeed: no movement speed attribute is present");
        this.speed = speed;
    }

    @Override
    public void setHealth(double health) {
        this.health = health;
    }

    @Override
    public void setMaxHealth(double maxHealth) {
        this.maxHealth = maxHealth;
    }

    @Override
    public void setDamage(double damage) {
        AttributeInstance attribute = livingEntity.getAttribute(Attribute.ATTACK_DAMAGE);
        if (attribute != null)
            attribute.setBaseValue(damage);
        this.damage = damage;
    }

    @Override
    public void setShowHealth(boolean showHealth) {
        this.showHealth = showHealth;
    }

    @Override
    public void addHealth(double health) {
        double currentHealth = getHealth();
        setHealth(Math.min(currentHealth + health, getMaxHealth()));
    }

    @Override
    public void subHealth(double health) {
        double currentHealth = getHealth();
        setHealth(Math.max(currentHealth - health, 0));
    }

    @Override
    public boolean kill(@Nullable IGamePlayer gamePlayer, DamageReason reason) {
        if (!isAlive())
            return false;

        // Call the death event
        GameLivingEntityDeathEvent deathEvent = new GameLivingEntityDeathEvent(this, gamePlayer, reason);
        Bukkit.getPluginManager().callEvent(deathEvent);

        if (gamePlayer != null) {
            // Call the kill event
            GamePlayerKillGameLivingEntityEvent killEvent = new GamePlayerKillGameLivingEntityEvent(gamePlayer, this, reason);
            Bukkit.getPluginManager().callEvent(killEvent);
        }

        this.isAlive = false;
        List<IGameEntity> loots = getLootTableManager().dropRandomItems(game, entity.getLocation().add(.5, 0, .5));

        if (game != null) {
            game.removeEntity(this);
            game.addAllEntities(loots);

            if (isBoss())
                game.removeBoss(this);

            if (isImportant())
                game.subRemainingMobs(1);
        }

        if (entity instanceof Tameable tameable)
            tameable.setOwner(null);

        if (entity instanceof Damageable damageable) {
            damageable.setHealth(0.0);
        } else {
            entity.remove();
        }
        return true;
    }


    @Override
    public boolean checkHeadshot(Location hitLocation) {
        if (!mobConfig.isHeadshottable() || hitLocation == null)
            return false;

        double headSize = mobConfig.getHeadSize() / 2D;
        if (entity instanceof LivingEntity livingEntity) {
            double y = livingEntity.getEyeLocation().getY();
            return (hitLocation.getY() - headSize <= y && y <= hitLocation.getY() + headSize);
        }
        return false;
    }

    @Override
    public boolean isKillOnPassengerDeath() {
        return mobConfig.isKillOnPassengerDeath();
    }


    @Override
    public void applyEffect(GameEffectParameters effectParams, int durationTicks) {
        applyEffect(new GameEffectParameters(effectParams.effect(), durationTicks, effectParams.probability()));
    }

    @Override
    public void applyEffect(GameEffectParameters effectParams) {
        if (this.hasEffect(effectParams.effect()) &&
                this.getEffect(effectParams.effect()).getRemainingTicks() > effectParams.durationTicks()) {
            return;
        }

        if (this.hasEffect(effectParams.effect())) {
            this.removeEffect(effectParams.effect());
        }
        this.effects.add(new GameEffectInstance(effectParams));
        effectParams.effect().onStart(this, effectParams.durationTicks());
//        this.updateEffects();
    }


    protected void assignEffectData(IGameLivingEntity gameLivingEntity, int durationTicks) {
        IDataContainer data = gameLivingEntity.getDataContainer();

//        if (!data.isInStringArray("effects", id))
//            data.appendString("effects", this.id);
//        data.setLong(id + ".start-time", System.currentTimeMillis());
//        data.setLong(id + ".duration-millis", GameUtil.ticksToMillis(durationTicks));
//        data.setInt(id + ".iterations", 0);
    }

    @Override
    public void updateEffects() {
        List<GameEffectInstance> effects = List.copyOf(getEffects());

        for (int i = effects.size()-1; i >= 0; i--) {
            GameEffectInstance effectInst = effects.get(i);
            GameEffect effect = effectInst.getEffect();

            long timeElapsed = System.currentTimeMillis() - effectInst.getStartTime();
            int iterations = effectInst.getIterations();
            if (timeElapsed > iterations * effect.getIntervalMillis()) {
                effect.update(this);

                this.forAllTotalElements((myElement) -> {
                    for (Element effectElement : effect.getElements()) {
                        ChemistryManager.getInstance().applyReaction(this, myElement, effectElement);
                    }
                });

                effectInst.addIteration();
            }
            if (timeElapsed > effectInst.getDurationMillis()) {
                this.removeEffect(effect);
            }
        }
    }

    @Override
    public GameEffectInstance getEffect(GameEffect effect) {
        return this.getEffect(effect.getId());
    }

    @Override
    public GameEffectInstance getEffect(String effectId) {
        return this.effects.stream()
                .filter(effectInst -> effectInst.getEffect().getId().equals(effectId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean removeEffect(String effectId) {
        return this.removeEffect(ChemistryManager.getInstance().getEffect(effectId));
    }
    @Override
    public boolean removeEffect(GameEffect effect) {
        if (effect == null)
            return false;

        boolean success = this.effects.removeIf(effectInst -> effectInst.getEffect().equals(effect));
        if (success)
            effect.onEffectEnd(this);
        return success;
    }

    @Override
    public boolean hasEffect(GameEffect effect) {
        if (effect == null)
            return false;

        return this.effects.stream().anyMatch((GameEffectInstance effectInst) ->
            effectInst.getEffect().equals(effect)
        );
    }

    @Override
    public List<String> getEffectIds() {
        return this.effects.stream().map(effectInst -> effectInst.getEffect().getId()).toList();
    }

    @Override
    public ArrayList<GameEffectInstance> getEffects() {
        return this.effects;
    }

    /**
     * Returns all the elements associated with this GameLivingEntity, joining its elements with the elements
     * of the currently applied effects. Should not be called too often, since it constructs a Set. If you need
     * to iterate through all elements, use `forAllTotalElements`.
     * @return All the elements associated with this GameLivingEntity
     */
    @Override
    public HashSet<Element> getTotalElements() {
        HashSet<Element> elements = new HashSet<>(this.elements);
        for (GameEffectInstance effectInst : getEffects()) {
            elements.addAll(effectInst.getEffect().getElements());
        }
        return elements;
    }

    @Override
    public ArrayList<Element> getElements() {
        return this.elements;
    }

    @Override
    public boolean hasElement(Element element) {
        return elements.contains(element);
    }
    @Override
    public boolean hasElement(String elementName) {
        return this.mobConfig.getElements().contains(ChemistryManager.getInstance().getElement(elementName));
    }


    /**
     * Runs through all the elements associated with this GameLivingEntity and applies the function given as parameter.
     * These include the entity's elements, and those of its currently applied effects.
     * @param consumer A function taking an Element as a parameter.
     */
    @Override
    public void forAllTotalElements(Consumer<Element> consumer) {
        HashSet<Element> alreadySeen = new HashSet<>();
        for (GameEffectInstance effect: List.copyOf(getEffects())) {
            for (Element element: effect.getEffect().getElements()) {
                if (!alreadySeen.contains(element)) {
                    consumer.accept(element);
                    alreadySeen.add(element);
                }
            }
        }
        for (Element element: this.mobConfig.getElements()) {
            if (!alreadySeen.contains(element)) {
                consumer.accept(element);
                alreadySeen.add(element);
            }
        }
    }

    @Override
    public void knockback(IGameEntity attacker, double amount) {
        if (!(attacker instanceof LivingEntity))
            return;

        amount *= knockback;
        Location attackerLoc = attacker.getEntity().getLocation();
        Location entityLoc = entity.getLocation();

        Vector knockbackVec = entityLoc.toVector().subtract(attackerLoc.toVector()).normalize().multiply(amount);
        try {
            entity.setVelocity(entity.getVelocity().clone().add(knockbackVec));
        } catch (IllegalArgumentException ignored) {}
    }

    @Override
    public void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason) {
        damage(attacker, amount, reason, null);
    }

    @Override
    public void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason, boolean isBonusDamage) {
        this.damage(attacker, amount, reason, null, isBonusDamage);
    }

    @Override
    public void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation) {
        this.damage(attacker, amount, reason, damageLocation, null);
    }

    @Override
    public void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage) {
        this.finalApplyDamage(attacker, amount, reason, damageLocation, null, isBonusDamage);
    }

    @Override
    public void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation, IWeapon weapon) {
        if (livingEntity.getNoDamageTicks() > 0)
            return;
        if (!reason.equals(DamageReason.EXPLOSION) && !isDamageInteractionLegal(attacker, damageLocation))
            return;

        Damageable damageable = (Damageable) entity;

        ExtraDamageInfo damageInfo = this.computeExtraDamage(attacker, amount, reason, damageLocation);
        amount = damageInfo.amount();

        damageable.damage(amount);

        this.finalApplyDamage(attacker, amount, reason, damageLocation, weapon, damageInfo.isBonusDamage());
    }

    protected void finalApplyDamage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation, IWeapon weapon, boolean isBonusDamage) {
        Location loc = entity.getLocation();

        if (getHealth() < 0) {
            LoggerUtil.warning("GameLivingEntity.finalApplyDamage: attempt to call onHurt of entity with no 'life' data");
            return;
        }

        IGameLivingEntity living = attacker instanceof IGameLivingEntity tempLiving ? tempLiving : null;
        IGamePlayer gamePlayer = living instanceof IGamePlayer ? (IGamePlayer) living : null;
        if (living != null) {
            // Call entity damage entity event
            GameLivingEntityDamageGameLivingEntityEvent damageEvent = new GameLivingEntityDamageGameLivingEntityEvent(living, this, amount);
            Bukkit.getPluginManager().callEvent(damageEvent);
            if (damageEvent.isCancelled()) return;
            amount = damageEvent.getDamage();

            if (this instanceof IGamePlayer currentPlayer) {
                // Call game player damage entity event
                GamePlayerDamagedByGameLivingEntityEvent event = new GamePlayerDamagedByGameLivingEntityEvent(currentPlayer, living, amount);
                Bukkit.getPluginManager().callEvent(event);
                if (event.isCancelled()) return;
                amount = event.getDamage();
            }
        }

        if (gamePlayer != null) {
            // Call game player damage entity event
            GamePlayerDamageGameEntityEvent event = new GamePlayerDamageGameEntityEvent(gamePlayer, reason, this, amount);
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) return;
            amount = event.getDamage();
        }

        // Call the game entity damaged event
        GameLivingEntityDamagedEvent damagedEvent = new GameLivingEntityDamagedEvent(this, gamePlayer, living, reason, amount);
        Bukkit.getPluginManager().callEvent(damagedEvent);
        if (damagedEvent.isCancelled()) return;
        amount = damagedEvent.getDamage();

        if (attacker != null && (reason == DamageReason.RAYCAST || reason == DamageReason.EXPLOSION || reason == DamageReason.PROJECTILE)) {
            if (weapon != null) {
                this.knockback(attacker, weapon.getKnockback());
            } else {
                this.knockback(attacker, 1);
            }
        }

        // Subtract life
        subHealth(amount);
        if (!(livingEntity instanceof GamePlayer))
            livingEntity.setNoDamageTicks(livingEntity.getMaximumNoDamageTicks());

        // Summon invisible Armor Stand with damage quantity
        String floatingTextPrefix = switch (reason) {
            case FROST -> "§b";
            case FIRE -> "§e";
            default -> "§c";
        };
        if (isBonusDamage) {
            Location ptcLoc = damageLocation == null ? entity.getLocation().clone().add(0, entity.getHeight(), 0) : damageLocation;
            entity.getWorld().spawnParticle(Particle.CRIT, ptcLoc, 12, 0, 0, 0, 0.4);
            floatingTextPrefix = "§l§6";
        }
        FloatingDisplay.spawnFloatingText(loc, floatingTextPrefix + Math.round(amount), 1.0, 10);

        if (this.getMobConfig().isShowHPAfterDamage() && !isShowHealth()) {
            setShowHealth(true);
            this.initHPBar();
        }

        if (reason == DamageReason.MELEE || reason == DamageReason.MELEE_WEAK || reason == DamageReason.ENTITY_MELEE) {
            if (living != null) {
                // Revenge armor effects
                this.applyRandomArmorRevengeEffects(living);
                // Electric spark
                this.applyRevengeShock(living);

                // Armor thorns
                double thornsPercentage = ArmorManager.getInstance().getThornsPercentage(this);
                if (thornsPercentage > 0.0) {
                    double damage = thornsPercentage * ArmorManager.getInstance().getTotalDefense(this);
                    living.damage(this, damage, DamageReason.THORNS);
                }
            }
        }

        this.updateName();

        // Kill
        if (getHealth() <= 0)
            kill(gamePlayer, reason);

        // Sounds
        if (attacker instanceof Player player && (reason == DamageReason.RAYCAST || reason == DamageReason.PROJECTILE)) {
            float hitSoundPitch = 1.0f;
            if (isBonusDamage) hitSoundPitch = 1.4f;
            player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, hitSoundPitch);
        }
    }

    private void applyRevengeShock(IGameLivingEntity gameAttacker) {
        for (IArmor armor : getArmors()) {
            if (armor.getRevengeShock() != null) {
                armor.getRevengeShock().spawn(this, gameAttacker, null);
            }
        }
    }

    @Override
    public ExtraDamageInfo computeExtraDamage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation) {
        boolean isBonusDamage = false;
        if (!mobConfig.requiresHeadshot() && this.checkHeadshot(damageLocation)) {
            amount *= HEADSHOT_MULTIPLIER;
            isBonusDamage = true;
        }

        if (reason == DamageReason.MELEE_WEAK) {
            amount = 1;
            isBonusDamage = false;
        }

        // TODO: deal more ice damage to fire type enemies
        return new ExtraDamageInfo(amount, isBonusDamage);
    }

    @Override
    public void updateName() {
        int roundHealth = (int) Math.ceil(health);

        GameMath math = new GameMath();

        entity.setCustomName(Text.format("ui.health-bar",
                (isEnemy() ? "§r" : "§a") + roundHealth,
                UIManager.getBar(
                        (int) Math.round(health), (int) maxHealth,
                        math.clamp((int) (maxHealth / 6), 5, 50),
                        (health <= maxHealth * 0.2) ? "§c" : (isEnemy() ? "§r" : "§a")
                )
        ));

        entity.setCustomNameVisible(showHealth);
    }

    @Override
    public void initHPBar() {
        // Show HP bar
        this.livingEntity.setCustomNameVisible(true);
        this.updateName();

        if (this.isInvisible()) {
            // Use an armor stand to show invisible mobs' HP
            LivingEntity livingEntity = this.getLivingEntity();
            livingEntity.setInvisible(true);
            FloatingDisplay.spawnFollowingText(this, new Vector3d(0, livingEntity.getHeight(), 0), " ",
                    armorStand -> armorStand.setCustomName(livingEntity.getCustomName()));
        }
    }

    private void applyRandomArmorRevengeEffects(IGameLivingEntity victim) {
        GameMath math = new GameMath(game.getRandom());
        for (Armor armor: this.getArmors()) {
            // TODO use probability directly in applyEffect
            for (GameEffectParameters effectParams: armor.getRevengeEffects()) {
                if (math.randDoubleUnit() < effectParams.probability()) {
                    double duration = effectParams.durationTicks() * ArmorManager.getInstance().getEffectDurationBonus(this);
                    victim.applyEffect(effectParams, (int) duration);
                }
            }
        }
    }

    @Override
    public ArrayList<Armor> getArmors() {
        ArrayList<Armor> armors = new ArrayList<>();
        EntityEquipment equipment = getLivingEntity().getEquipment();
        if (equipment == null)
            return armors;

        for (ItemStack itemStack: equipment.getArmorContents()) {
            Armor armor = ArmorManager.getInstance().getArmor(itemStack);
            if (armor != null) {
                armors.add(armor);
            }
        }

        return armors;
    }

    @Override
    public double getHealth() {
        return health;
    }

    @Override
    public double getDamage() {
        return damage;
    }

    @Override
    public LivingEntity getLivingEntity() {
        return livingEntity;
    }

    public EntityEquipment getEquipment() {
        return livingEntity.getEquipment();
    }

    public void setElements(ArrayList<Element> elements) {
        this.elements = elements;
    }

    public void setKnockback(double knockback) {
        if (!(entity instanceof Attributable mob))
            return;

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.ATTACK_KNOCKBACK);
        if (attribute != null)
            attribute.setBaseValue(knockback);
        else
            LoggerUtil.warning("Enemy.setKnockback: no knockback attribute is present");
        this.knockback = knockback;
    }

    @Override
    public void setKnockbackResistance(double knockbackResistance) {
        if (!(entity instanceof Attributable mob))
            return;

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (attribute != null)
            attribute.setBaseValue(knockbackResistance);
        else
            LoggerUtil.warning("Enemy.setKnockbackResistance: no knockback resistance attribute is present");
        this.kbResistance = knockbackResistance;
    }

    @Override
    public void setScale(double scale) {
        if (!(entity instanceof Attributable mob))
            return;

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.SCALE);
        if (attribute != null)
            attribute.setBaseValue(scale);
        else
            LoggerUtil.warning("Enemy.setScale: no scale attribute is present");
        this.scale = scale;
    }

    @Override
    public void setStepHeight(double stepHeight) {
        if (!(entity instanceof Attributable mob))
            return;

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.STEP_HEIGHT);
        if (attribute != null)
            attribute.setBaseValue(stepHeight);
        else
            LoggerUtil.warning("Enemy.setStepHeight: no step height attribute is present");
        this.stepHeight = stepHeight;
    }

    @Override
    public void setGravity(double gravity) {
        if (!(entity instanceof Attributable mob))
            return;

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.GRAVITY);
        if (attribute != null)
            attribute.setBaseValue(gravity);
        else
            LoggerUtil.warning("Enemy.setGravity: no gravity attribute is present");
        this.gravity = gravity;
    }

    @Override
    public void setJumpStrength(double jumpStrength) {
        if (!(entity instanceof Attributable mob))
            return;

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.JUMP_STRENGTH);
        if (attribute != null)
            attribute.setBaseValue(jumpStrength);
        else
            LoggerUtil.warning("Enemy.setJumpStrength: no jump strength attribute is present");
        this.jumpStrength = jumpStrength;
    }

    @Override
    public void setBurningTime(double burnTime) {
        if (!(entity instanceof Attributable mob))
            return;

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.BURNING_TIME);
        if (attribute != null)
            attribute.setBaseValue(burnTime);
        else
            LoggerUtil.warning("Enemy.setBurningTime: no burning time attribute is present");
        this.burningTime = burnTime;
    }

    public void setLootTable(LootTableContainer lootTable) {
        this.lootTable = lootTable;
    }

    public void setRange(double range) {
        this.range = range;
    }

}
