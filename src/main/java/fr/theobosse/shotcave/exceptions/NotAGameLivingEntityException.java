package fr.theobosse.shotcave.exceptions;

public class NotAGameLivingEntityException extends NotAGameEntityException {
    public NotAGameLivingEntityException(String message) {
        super("NotAGameLivingEntityException :: " + message);
    }
}
