package fr.theobosse.shotcave.api.entities;

public interface IGameAlly extends IGameLivingEntity {

    int getLifespan();

    IGamePlayer getOwner();

}
