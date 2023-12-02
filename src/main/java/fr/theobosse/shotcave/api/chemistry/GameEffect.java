package fr.theobosse.shotcave.api.chemistry;

import fr.theobosse.shotcave.api.IShotcave;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.tool.GameUtil;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;

public abstract class GameEffect {
    private final String id;
    private final ArrayList<Element> elements;
    private final long intervalMillis;

    public GameEffect(IShotcave shotcave, ConfigurationSection config) {
        this.id = config.getName();
        this.elements = shotcave.getChemistryManager().getElements(config.getStringList("elements"));

        this.intervalMillis = GameUtil.ticksToMillis(config.getInt("interval"));
    }

    public abstract void startEffect(IGameLivingEntity gameLivingEntity, int durationTicks);

    public abstract void onEffectEnd(IGameLivingEntity gameLivingEntity);

    public abstract void update(IGameLivingEntity gameLivingEntity);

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
