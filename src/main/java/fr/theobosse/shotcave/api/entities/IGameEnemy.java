package fr.theobosse.shotcave.api.entities;

public interface IGameEnemy extends IGameLivingEntity {

    IGameEnemy getEnemyDeathSpawn();
    int getMinEnemyDeathSpawn();
    int getMaxEnemyDeathSpawn();
    boolean doDeathSpawn();

    double getRange();
    double getHeadSize();
    boolean requiresHeadshot();

}
