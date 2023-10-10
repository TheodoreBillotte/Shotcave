package fr.theobosse.shotcave.api.entities;

public interface IAlly extends IGameLivingEntity {

    int getLifespan();

    IGamePlayer getOwner();

}
