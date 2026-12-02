package exceptions;

public class IllegalUserDataException extends RuntimeException {
    public IllegalUserDataException(String message) {
        super(message);
    }
}
