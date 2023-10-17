package fr.theobosse.shotcave.errors;

public class NotAGameLivingEntityException extends NotAGameEntityException {
    public NotAGameLivingEntityException(String message) {
        super("NotAGameLivingEntityException :: " + message);
    }
}
