package mobility.errors;

public class StationFullException extends RentalRejectedException {

    private static final long serialVersionUID = 1L;

    public StationFullException(String message) {
        super(message);
    }
}