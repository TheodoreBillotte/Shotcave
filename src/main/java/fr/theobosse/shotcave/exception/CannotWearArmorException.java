package fr.theobosse.shotcave.exception;

public class CannotWearArmorException extends Exception {
    public CannotWearArmorException(String message) {
        super("CannotWearArmorException :: " + message);
    }
}
