package fr.theobosse.shotcave.errors;

public class NotAnAllyException extends NotAGameLivingEntityException {
    public NotAnAllyException(String message) {
        super("NotAnAllyException :: " + message);
    }
}
