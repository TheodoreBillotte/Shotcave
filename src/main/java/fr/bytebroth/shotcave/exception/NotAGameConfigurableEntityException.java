package fr.bytebroth.shotcave.exception;

public class NotAGameConfigurableEntityException extends NotAGameEntityException {

    public NotAGameConfigurableEntityException(String message) {
        super("NotAGameConfigurableEntityException :: " + message);
    }

}
