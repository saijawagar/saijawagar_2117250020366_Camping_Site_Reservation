package campingserver;

public class BookingService {
    private final BookingGrid grid = new BookingGrid();
    private final WeatherRules rules = new WeatherRules();
    private final Cache<String, Camper> cache = new Cache<>();
    private final Storage storage;
    private final BookingLog log;

    public BookingService(Storage storage, BookingLog log) {
        this.storage = storage;
        this.log = log;
    }

    public BookingGrid grid() {
        return grid;
    }

    public WeatherRules rules() {
        return rules;
    }

    public void loadBookings() throws StorageException {
        storage.loadBookings(grid);
    }

    public Camper findOrCreateCamper(String name, String phone) throws StorageException {
        Camper cached = cache.get(phone);
        if (cached != null && cached.getName().equals(name)) return cached;
        Camper found = storage.findOrCreateCamper(name, phone);
        if (found != null) cache.put(phone, found);
        return found;
    }

    public String updateWeather(float t, float h, int r) {
        boolean before = rules.isPaused();
        boolean after = rules.update(t, h, r);
        if (before != after) {
            log.add("STATUS " + rules.status() + " temp=" + t + " hum=" + h + " rain=" + r);
            try {
                storage.setStatus(rules.status());
            } catch (StorageException e) {
                System.out.println("Could not save status");
            }
        }
        return rules.status();
    }

    public synchronized int book(String name, String phone, int siteNo, int dayNo) throws BookingException {
        if (rules.isPaused()) throw new BookingException(403, "PAUSED");
        String cleanName = name == null ? "" : name.trim();
        String cleanPhone = phone == null ? "" : phone.trim();
        if (cleanName.isEmpty() || cleanPhone.isEmpty()) throw new BookingException(400, "INVALID_INPUT");
        int site = siteNo - 1;
        int day = dayNo - 1;
        if (!grid.isFree(site, day)) throw new BookingException(409, "UNAVAILABLE");
        Camper camper;
        try {
            camper = findOrCreateCamper(cleanName, cleanPhone);
        } catch (StorageException e) {
            throw new BookingException(500, "DATABASE_ERROR");
        }
        int bookingId = storage.saveBooking(camper.getId(), site, day);
        if (bookingId <= 0) throw new BookingException(409, "UNAVAILABLE");
        grid.book(site, day, camper.getId());
        log.add("BOOKED #" + bookingId + " " + camper.getName() + " (" + camper.getPhone() + ") site=" + siteNo + " day=" + dayNo);
        return bookingId;
    }
}
