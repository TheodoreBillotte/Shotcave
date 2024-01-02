package fr.bytebroth.shotcave.exception;

public class NotAnEnemyException extends NotAGameLivingEntityException {
    public NotAnEnemyException(String message) {
        super("NotAnEnemyException :: " + message);
    }
}
