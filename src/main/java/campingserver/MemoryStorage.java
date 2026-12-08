package campingserver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemoryStorage implements Storage {
    private final List<Camper> campers = new ArrayList<>();
    private final Map<String, Integer> bookings = new HashMap<>();
    private int nextCamperId = 3;
    private int nextBookingId = 1;

    public MemoryStorage() {
        campers.add(new Camper(1, "Camper 1", "9000000001"));
        campers.add(new Camper(2, "Camper 2", "9000000002"));
    }

    @Override
    public synchronized Camper findOrCreateCamper(String name, String phone) {
        for (int i = 0; i < campers.size(); i++) {
            Camper c = campers.get(i);
            if (c.getPhone().equals(phone)) {
                if (!c.getName().equals(name)) {
                    Camper updated = new Camper(c.getId(), name, phone);
                    campers.set(i, updated);
                    return updated;
                }
                return c;
            }
        }
        Camper created = new Camper(nextCamperId++, name, phone);
        campers.add(created);
        return created;
    }

    @Override
    public void loadBookings(BookingGrid grid) {
    }

    @Override
    public synchronized int saveBooking(int camperId, int site, int day) {
        String key = site + "-" + day;
        if (bookings.containsKey(key)) return -1;
        bookings.put(key, camperId);
        return nextBookingId++;
    }

    @Override
    public void setStatus(String status) {
    }
}
