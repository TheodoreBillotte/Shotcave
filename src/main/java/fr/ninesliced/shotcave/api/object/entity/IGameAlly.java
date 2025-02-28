package fr.ninesliced.shotcave.api.object.entity;

public interface IGameAlly extends IGameLivingEntity {

       /////////////////////
     //     GETTERS     //
    /////////////////////

    public IGamePlayer getSummoner();

       /////////////////////
     //     SETTERS     //
    /////////////////////

    public void setSummoner(IGamePlayer summoner);

}
