package mobility;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import mobility.errors.*;
import mobility.logging.*;

public class MobilityService {
    private final List<Rental> rentals = new ArrayList<>();
    private final EventLogger logger;

    public MobilityService() {
        this(new FileEventLogger(Path.of("mobility.log")));
    }

    public MobilityService(EventLogger logger) {
        if (logger == null) throw new IllegalArgumentException("Invalid logger");
        this.logger = logger;
    }

    public List<Rental> getActiveRentals() {
        List<Rental> active = new ArrayList<>();
        for (Rental rental : rentals) {
            if (rental.isActive()) active.add(rental);
        }
        return active;
    }

    public Rental rentBike(User user, Bike bike, Station station, LocalDateTime startTime) {
        Rental rental;
        try {
            if (user == null || bike == null || station == null || startTime == null) {
                throw new IllegalArgumentException("Invalid rental request");
            }
            if (!bike.canBeRented()) throw new RentalRejectedException("Bike cannot be rented");
            if (!station.containsBike(bike)) {
                throw new IllegalArgumentException("Bike does not belong to this station");
            }
            for (Rental active : getActiveRentals()) {
                if (active.getBike() == bike) throw new RentalRejectedException("Bike already rented");
            }
            rental = new Rental(user, bike, startTime);
            station.removeBike(bike);
            bike.markRented();
            rentals.add(rental);
        } catch (IllegalArgumentException | RentalRejectedException e) {
            logError("Rental refused: " + e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            logError("Rental processing error: " + e.getMessage());
            throw new RentalProcessingException("Rental processing failed", e);
        }
        logInfo("Rental accepted: " + bike.getId());
        return rental;
    }

    public void returnBike(Rental rental, Station station, LocalDateTime returnTime) {
        try {
            if (rental == null || station == null || returnTime == null) {
                throw new IllegalArgumentException("Invalid return request");
            }
            if (!rental.isActive()) throw new RentalRejectedException("Rental already finished");
            if (returnTime.isBefore(rental.getStartTime())) {
                throw new IllegalArgumentException("Invalid return time");
            }
            if (station.isFull()) throw new StationFullException("Station is full");
            if (station.containsBike(rental.getBike()) || rental.getBike().isAvailable()) {
                throw new RentalRejectedException("Invalid bike state");
            }
            rental.finish(returnTime);
            rental.getBike().markReturned();
            station.addBike(rental.getBike());
        } catch (IllegalArgumentException | RentalRejectedException e) {
            logError("Return refused: " + e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            logError("Return processing error: " + e.getMessage());
            throw new RentalProcessingException("Return processing failed", e);
        }
        logInfo("Return accepted: " + rental.getBike().getId());
    }

    private void logInfo(String message) {
        try {
            logger.logInfo(message);
        } catch (IOException | RuntimeException e) {
            System.err.println("Logging failed: " + e.getMessage());
        }
    }

    private void logError(String message) {
        try {
            logger.logError(message);
        } catch (IOException | RuntimeException e) {
            System.err.println("Logging failed: " + e.getMessage());
        }
    }
}