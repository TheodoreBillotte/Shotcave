package fr.theobosse.shotcave.errors;

public class NotAnEnemyException extends NotAGameLivingEntityException {
    public NotAnEnemyException(String message) {
        super("NotAnEnemyException :: " + message);
    }
}
