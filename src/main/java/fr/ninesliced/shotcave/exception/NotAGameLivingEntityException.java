package fr.ninesliced.shotcave.exception;

public class NotAGameLivingEntityException extends NotAGameEntityException {
    public NotAGameLivingEntityException(String message) {
        super("NotAGameLivingEntityException :: " + message);
    }
}
