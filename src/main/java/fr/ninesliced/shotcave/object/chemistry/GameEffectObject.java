package fr.ninesliced.shotcave.object.chemistry;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectApplyEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameEffectRemoveEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameEffectUpdateEvent;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Bukkit;

public class GameEffectObject extends GameObject implements IGameEffectObject {

    private final IGameEffect effect;
    private final ContextVariables context;
    private final IGameLivingEntity entity;
    private int interval;
    private int duration;

    private int tickCount = 0;

    public GameEffectObject(IGame game, IGameEffect effect, IGameLivingEntity entity, int duration) {
        super(game);

        this.interval = effect.getInterval();
        this.duration = duration;
        this.effect = effect;
        this.entity = entity;

        this.context = new ContextVariables();
        this.setVariables(this.context, "effect");

        GameEffectApplyEvent event = new GameEffectApplyEvent(this);
        Bukkit.getPluginManager().callEvent(event);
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
            onRemove();
        }
    }

    @Override
    public void remove() {
        onRemove();
    }

    private void onApply() {
        GameEffectApplyEvent event = new GameEffectApplyEvent(this);
        Bukkit.getPluginManager().callEvent(event);

        entity.applyEffect(this);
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
