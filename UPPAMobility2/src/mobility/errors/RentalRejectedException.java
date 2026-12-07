package mobility.errors;

public class RentalRejectedException extends IllegalStateException {

    private static final long serialVersionUID = 1L;

    public RentalRejectedException(String message) {
        super(message);
    }
}