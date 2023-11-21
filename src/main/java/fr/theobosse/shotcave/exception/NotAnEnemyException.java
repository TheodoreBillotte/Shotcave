package fr.theobosse.shotcave.exception;

public class NotAnEnemyException extends NotAGameLivingEntityException {
    public NotAnEnemyException(String message) {
        super("NotAnEnemyException :: " + message);
    }
}
