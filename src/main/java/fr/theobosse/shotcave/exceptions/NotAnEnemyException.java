package fr.theobosse.shotcave.exceptions;

public class NotAnEnemyException extends NotAGameLivingEntityException {
    public NotAnEnemyException(String message) {
        super("NotAnEnemyException :: " + message);
    }
}
