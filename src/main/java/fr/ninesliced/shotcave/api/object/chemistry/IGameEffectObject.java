package fr.ninesliced.shotcave.api.object.chemistry;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;

public interface IGameEffectObject extends IModularObject {
    int getInterval();
    void setInterval(int interval);

    int getDuration();
    void setDuration(int duration);

    int getRemainingTicks();
    int getElapsedTicks();

    IGameLivingEntity getEntity();
    IGameEntity getSource();
    IGameEffect getEffect();

    void tick();
    void remove();
}
