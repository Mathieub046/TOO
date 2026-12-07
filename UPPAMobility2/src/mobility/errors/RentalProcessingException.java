package mobility.errors;

public class RentalProcessingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RentalProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}