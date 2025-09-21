package vn.jitsu.bookingservice.common.exception;

public class BookingNotAllowedException extends Exception{
    public BookingNotAllowedException(String message) {
        super(message);
    }

    public BookingNotAllowedException(String message, Throwable cause) {
        super(message, cause);
    }
}
