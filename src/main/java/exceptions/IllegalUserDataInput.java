package exceptions;

public class IllegalUserDataInput extends RuntimeException {
    public IllegalUserDataInput(String message) {
        super(message);
    }
}
