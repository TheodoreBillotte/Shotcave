package fr.bytebroth.shotcave.exception;

public class NotAnAllyException extends NotAGameLivingEntityException {
    public NotAnAllyException(String message) {
        super("NotAnAllyException :: " + message);
    }
}
