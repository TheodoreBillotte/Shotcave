package fr.bytebroth.shotcave.exception;

public class NotAGameLivingEntityException extends NotAGameEntityException {
    public NotAGameLivingEntityException(String message) {
        super("NotAGameLivingEntityException :: " + message);
    }
}
