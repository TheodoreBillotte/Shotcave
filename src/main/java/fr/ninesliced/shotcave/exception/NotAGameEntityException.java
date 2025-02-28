package fr.ninesliced.shotcave.exception;

public class NotAGameEntityException extends Exception {

    public NotAGameEntityException(String message) {
        super("NotAGameEntityException :: " + message);
    }

}
