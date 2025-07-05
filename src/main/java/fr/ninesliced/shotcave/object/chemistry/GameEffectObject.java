package fr.ninesliced.shotcave.object.chemistry;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectApplyEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameEffectRemoveEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameEffectUpdateEvent;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.ui.FloatingDisplay;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Bukkit;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Transformation;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class GameEffectObject extends GameObject implements IGameEffectObject {

    private final IGameEffect effect;
    private final ContextVariables context;
    private final IGameLivingEntity entity;
    private final IGameEntity source;
    private BlockDisplay block = null;
    private int interval;
    private int duration;

    private int tickCount = 0;

    public GameEffectObject(IGameEffect effect, IGameLivingEntity entity, IGameEntity source, int duration) {
        super(entity.getGame());

        this.interval = effect.getInterval();
        this.duration = duration;
        this.effect = effect;
        this.entity = entity;
        this.source = source;

        this.context = new ContextVariables();
        this.setVariables(this.context, "effect");

        GameEffectApplyEvent event = new GameEffectApplyEvent(this);
        Bukkit.getPluginManager().callEvent(event);

        LivingEntity livingEntity = entity.getLivingEntity();
        float width = (float) livingEntity.getWidth() + 0.1f;
        long startTime = System.currentTimeMillis();

        if (!this.effect.getBlock().isAir()) {
            this.block = FloatingDisplay.spawnFollowingBlockDisplay(
                    entity,
                    new Vector3d(0, livingEntity.getHeight() - width / 2, 0),
                    effect.getBlock(),
                    (e -> {
                        if (!(e instanceof BlockDisplay display))
                            return;
                        display.setTransformation(new Transformation(
                                new Vector3f(-width / 2, -width / 2, -width / 2),
                                display.getTransformation().getLeftRotation(),
                                new Vector3f(width, width, width),
                                display.getTransformation().getRightRotation()
                        ));
                    })
            );
        }
    }

    @Override
    public int getInterval() {
        return this.interval;
    }

    @Override
    public void setInterval(int interval) {
        this.interval = interval;
    }

    @Override
    public int getDuration() {
        return this.duration;
    }

    @Override
    public void setDuration(int duration) {
        this.duration = duration;
    }

    @Override
    public int getRemainingTicks() {
        return this.duration - this.tickCount;
    }

    @Override
    public int getElapsedTicks() {
        return this.tickCount;
    }

    @Override
    public IGameLivingEntity getEntity() {
        return this.entity;
    }

    @Override
    public IGameEntity getSource() {
        return this.source;
    }

    @Override
    public IGameEffect getEffect() {
        return this.effect;
    }

    @Override
    public void tick() {
        tickCount += 1;
        if (tickCount % interval == 0) {
            onUpdate();
        }

        if (tickCount >= duration) {
            remove();
        }
    }

    @Override
    public void remove() {
        onRemove();

        this.entity.getEffects().removeIf(effectInst -> effectInst.getEffect().equals(effect));
        if (this.block != null && !this.block.isDead()) {
            this.block.remove();
            this.block = null;
        }
    }

    private void onRemove() {
        GameEffectRemoveEvent event = new GameEffectRemoveEvent(this);
        Bukkit.getPluginManager().callEvent(event);
    }

    private void onUpdate() {
        GameEffectUpdateEvent event = new GameEffectUpdateEvent(this);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public ContextVariables getContextVariables() {
        return this.context;
    }

    @Override
    public void setVariables(ContextVariables contextVariables, String id) {
        contextVariables.setInt(id + "_interval", () -> this.interval, value -> this.interval = value);
        contextVariables.setInt(id + "_duration", () -> this.duration, value -> this.duration = value);
    }
}
