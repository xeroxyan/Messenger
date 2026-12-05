package library.exception;

/**
 * Thrown when the user enters invalid data in a form.
 * The message is shown to the user as it is.
 */
public class ValidationException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
