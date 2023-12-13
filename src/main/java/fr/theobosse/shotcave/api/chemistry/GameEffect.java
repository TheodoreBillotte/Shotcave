package fr.theobosse.shotcave.api.chemistry;

import fr.theobosse.shotcave.api.IShotcave;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.game.GameRunnable;
import fr.theobosse.shotcave.tool.GameUtil;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;

/**
 * Represents an effect that can be applied to a GameLivingEntity.
 */
public abstract class GameEffect {
    private final String id;
    private final ArrayList<Element> elements;
    private final long intervalMillis;

    /**
     * Constructor for {@code GameEffect}. Please note that parameters like the duration of the effect are
     * not contained in this class. For this, see {@link GameEffectParameters} and {@link GameEffect#startEffect(IGameLivingEntity, int)}.
     * For the specification of the content of the configuration section, see [TODO].
     * @param shotcave The instance of the plugin
     * @param config A configuration section describing the parameters of the effect
     */
    public GameEffect(IShotcave shotcave, ConfigurationSection config) {
        this.id = config.getName();
        this.elements = shotcave.getChemistryManager().getElements(config.getStringList("elements"));

        this.intervalMillis = GameUtil.ticksToMillis(config.getInt("interval"));
    }

    /**
     * Starts the effect on an entity.
     * @param gameLivingEntity The entity to apply the effect to
     * @param durationTicks The duration of the effect
     */
    public abstract void startEffect(IGameLivingEntity gameLivingEntity, int durationTicks);

    /**
     * Called when the effect ends.
     * @param gameLivingEntity The entity whose effect was ended
     */
    public abstract void onEffectEnd(IGameLivingEntity gameLivingEntity);

    /**
     * Called for every effect the entity has on every call of {@link GameRunnable#run()}.
     * @param gameLivingEntity The entity whose effect is being applied
     */
    public abstract void update(IGameLivingEntity gameLivingEntity);

    /**
     * Returns lore text for the effect with the given parameters. For example, this text might appear when
     * the user hovers their mouse on a weapon that applies this effect.
     * @param effectParameters The parameters of the effect
     * @return The lore text corresponding to this effect and its parameters
     */
    public abstract String getLoreText(GameEffectParameters effectParameters);

    protected void assignEffectData(IGameLivingEntity gameLivingEntity, int durationTicks) {
        IDataContainer data = gameLivingEntity.getDataContainer();

        if (!data.isInStringArray("effects", id))
            data.appendString("effects", this.id);
        data.setLong(id + ".start-time", System.currentTimeMillis());
        data.setLong(id + ".duration-millis", GameUtil.ticksToMillis(durationTicks));
        data.setInt(id + ".iterations", 0);
    }

    public ArrayList<Element> getElements() {
        return elements;
    }

    public long getIntervalMillis() {
        return intervalMillis;
    }
    public double getIntervalSeconds() {
        return ((double) intervalMillis) / 1000;
    }

    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return "gameeffect:" + this.id;
    }

}
