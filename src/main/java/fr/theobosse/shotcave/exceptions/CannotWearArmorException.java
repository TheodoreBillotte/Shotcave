package fr.theobosse.shotcave.exceptions;

public class CannotWearArmorException extends Exception {
    public CannotWearArmorException(String message) {
        super("CannotWearArmorException :: " + message);
    }
}
