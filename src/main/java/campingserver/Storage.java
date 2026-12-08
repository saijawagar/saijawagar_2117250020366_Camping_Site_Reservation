package campingserver;

public interface Storage {
    Camper findOrCreateCamper(String name, String phone) throws StorageException;

    void loadBookings(BookingGrid grid) throws StorageException;

    int saveBooking(int camperId, int site, int day);

    void setStatus(String status) throws StorageException;
}
