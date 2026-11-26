import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class CarRentalSystem {

    // ---------------- domain ----------------

    private static final class Car {
        final String licensePlate;
        final int costPerDay;
        final int freeKmsPerDay;
        final int costPerKm;
        // Non-overlapping bookings keyed by start date, so overlap checks only need
        // to look at the two neighbours of a new range.
        final TreeMap<LocalDate, Booking> bookings = new TreeMap<>();

        Car(String licensePlate, int costPerDay, int freeKmsPerDay, int costPerKm) {
            this.licensePlate = licensePlate;
            this.costPerDay = costPerDay;
            this.freeKmsPerDay = freeKmsPerDay;
            this.costPerKm = costPerKm;
        }
    }

    private static final class Booking {
        final String orderId;
        final Car car;
        final LocalDate from;
        final LocalDate originalTill; // used for billing
        LocalDate blockedTill;        // what still blocks the car; shrinks/extends when the trip ends
        boolean started = false;
        boolean ended = false;
        int startOdometer;

        Booking(String orderId, Car car, LocalDate from, LocalDate till) {
            this.orderId = orderId;
            this.car = car;
            this.from = from;
            this.originalTill = till;
            this.blockedTill = till;
        }
    }

    // ---------------- state ----------------

    private final Map<String, Car> cars = new HashMap<>();
    private final Map<String, Booking> bookingsByOrder = new HashMap<>();

    // ---------------- API ----------------

    public synchronized void addCar(String licensePlate, int costPerDay, int freeKmsPerDay, int costPerKm) {
        if (licensePlate == null || licensePlate.trim().isEmpty() || cars.containsKey(licensePlate)) return;
        if (costPerDay < 0 || freeKmsPerDay < 0 || costPerKm < 0) return;
        cars.put(licensePlate, new Car(licensePlate, costPerDay, freeKmsPerDay, costPerKm));
    }

    public synchronized boolean bookCar(String orderId, String carLicensePlate, String fromDate, String tillDate) {
        if (orderId == null || orderId.trim().isEmpty() || bookingsByOrder.containsKey(orderId)) return false;
        Car car = cars.get(carLicensePlate);
        if (car == null) return false;

        LocalDate from = LocalDate.parse(fromDate);
        LocalDate till = LocalDate.parse(tillDate);
        if (from.isAfter(till)) return false;

        // Ranges [A..B] and [C..D] overlap iff A <= D and C <= B (inclusive).
        Map.Entry<LocalDate, Booking> before = car.bookings.floorEntry(from);   // starts on/before 'from'
        if (before != null && !before.getValue().blockedTill.isBefore(from)) return false;
        Map.Entry<LocalDate, Booking> after = car.bookings.ceilingEntry(from);  // starts on/after 'from'
        if (after != null && !after.getKey().isAfter(till)) return false;

        Booking booking = new Booking(orderId, car, from, till);
        car.bookings.put(from, booking);

    /** Returns the total trip cost, or -1 if the order is unknown, not started, or already ended. */

        LocalDate end = LocalDate.parse(endDate);
        LocalDate effectiveEnd = end.isAfter(b.originalTill) ? end : b.originalTill;

        long days = 1 + ChronoUnit.DAYS.between(b.from, effectiveEnd);
        long tripKms = finalOdometerReading - b.startOdometer;
        long extraKms = Math.max(0, tripKms - days * b.car.freeKmsPerDay);
       long total = days * b.car.costPerDay + extraKms * b.car.costPerKm;
        b.blockedTill = end.isBefore(b.from) ? b.from : end;
        b.ended = true;
        return (int) total;
    }

 
    public static void main(String[] args) {
        CarRentalSystem s = new CarRentalSystem();

        s.addCar("KA01AB1234", 1200, 100, 10);
        System.out.println(s.bookCar("ORD-1", "KA01AB1234", "2025-08-28", "2025-08-30")); // true
        s.startTrip("ORD-1", 5000);
        System.out.println(s.endTrip("ORD-1", 5250, "2025-08-29"));                       // 3600

        s.addCar("DL09CD4321", 1500, 120, 8);
        System.out.println(s.bookCar("ORD-2", "DL09CD4321", "2025-09-01", "2025-09-02")); // true
        s.startTrip("ORD-2", 20000);
        System.out.println(s.endTrip("ORD-2", 20550, "2025-09-04"));                      // 6560

        s.addCar("MH12EF9999", 1000, 80, 12);
        System.out.println(s.bookCar("ORD-3", "MH12EF9999", "2025-08-10", "2025-08-12")); // true
        System.out.println(s.bookCar("ORD-4", "MH12EF9999", "2025-08-12", "2025-08-15")); // false

        // Early return frees the car from the day after endDate; late return blocks through endDate.
        s.addCar("TN07GH1111", 1000, 100, 5);
        s.bookCar("ORD-5", "TN07GH1111", "2025-08-06", "2025-08-12");
        s.startTrip("ORD-5", 100);
        s.endTrip("ORD-5", 400, "2025-08-09");
        System.out.println(s.bookCar("ORD-6", "TN07GH1111", "2025-08-09", "2025-08-10")); // false
        System.out.println(s.bookCar("ORD-7", "TN07GH1111", "2025-08-10", "2025-08-11")); // true
    }
}
        // The car is blocked only through the actual end date: an early return frees the
        // remaining days, and a late return blocks bookings up to and including endDate.
    public synchronized int endTrip(String orderId, int finalOdometerReading, String endDate) {
        Booking b = bookingsByOrder.get(orderId);
        if (b == null || !b.started || b.ended) return -1;
        bookingsByOrder.put(orderId, booking);
        b.started = true;
    }
    }

        b.startOdometer = odometerReading;
    public synchronized void startTrip(String orderId, int odometerReading) {
        Booking b = bookingsByOrder.get(orderId);
        if (b == null || b.started || b.ended) return;

