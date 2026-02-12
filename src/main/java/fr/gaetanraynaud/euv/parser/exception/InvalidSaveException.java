package fr.gaetanraynaud.euv.parser.exception;

public class InvalidSaveException extends RuntimeException {

    public InvalidSaveException() {
    }

    public InvalidSaveException(String message) {
        super(message);
    }

    public InvalidSaveException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidSaveException(Throwable cause) {
        super(cause);
    }

    public InvalidSaveException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
