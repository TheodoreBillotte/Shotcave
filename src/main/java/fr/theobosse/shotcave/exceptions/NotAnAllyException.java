package fr.theobosse.shotcave.exceptions;

public class NotAnAllyException extends NotAGameLivingEntityException {
    public NotAnAllyException(String message) {
        super("NotAnAllyException :: " + message);
    }
}
