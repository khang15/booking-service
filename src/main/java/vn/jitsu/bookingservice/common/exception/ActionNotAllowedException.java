package vn.jitsu.bookingservice.common.exception;

public class ActionNotAllowedException extends Exception {
    public ActionNotAllowedException(String message) {
        super(message);
    }

    public ActionNotAllowedException(String message, Throwable cause) {
        super(message, cause);
    }
}
