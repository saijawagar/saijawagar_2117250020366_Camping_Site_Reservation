package campingserver;

public class BookingLoader extends Thread {
    private final BookingService service;

    public BookingLoader(BookingService service) {
        this.service = service;
    }

    @Override
    public void run() {
        for (int i = 0; i < 30; i++) {
            try {
                service.loadBookings();
                System.out.println("Bookings loaded");
                return;
            } catch (StorageException e) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    return;
                }
            }
        }
        System.out.println("Could not load bookings");
    }
}
