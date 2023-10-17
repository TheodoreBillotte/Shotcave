package fr.theobosse.shotcave.errors;

public class NotAGameEntityException extends Exception {

    public NotAGameEntityException(String message) {
        super("NotAGameEntityException :: " + message);
    }

}
