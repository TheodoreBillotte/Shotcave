package fr.theobosse.shotcave.exceptions;

public class NotAGameEntityException extends Exception {

    public NotAGameEntityException(String message) {
        super("NotAGameEntityException :: " + message);
    }

}
