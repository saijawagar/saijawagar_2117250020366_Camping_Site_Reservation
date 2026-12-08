package campingserver;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Db implements Storage {
    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null ? fallback : value;
    }

    private final String url = env("DB_URL", "jdbc:mysql://localhost:3306/camping?useSSL=false&allowPublicKeyRetrieval=true");
    private final String user = env("DB_USER", "root");
    private final String pass = env("DB_PASS", "");

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }

    @Override
    public Camper findOrCreateCamper(String name, String phone) throws StorageException {
        try (Connection c = connect()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT camper_id, name, phone FROM Camper WHERE phone = ?")) {
                ps.setString(1, phone);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        String existingName = rs.getString(2);
                        if (!existingName.equals(name)) {
                            try (PreparedStatement upd = c.prepareStatement("UPDATE Camper SET name = ? WHERE camper_id = ?")) {
                                upd.setString(1, name);
                                upd.setInt(2, id);
                                upd.executeUpdate();
                            }
                        }
                        return new Camper(id, name, rs.getString(3));
                    }
                }
            }
            try (PreparedStatement ins = c.prepareStatement("INSERT INTO Camper (name, phone) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                ins.setString(1, name);
                ins.setString(2, phone);
                ins.executeUpdate();
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    if (keys.next()) {
                        return new Camper(keys.getInt(1), name, phone);
                    }
                }
            }
            throw new StorageException("Could not create camper", new SQLException("No generated key"));
        } catch (SQLException e) {
            throw new StorageException("Could not read camper", e);
        }
    }

    @Override
    public void loadBookings(BookingGrid grid) throws StorageException {
        LocalDate today = LocalDate.now();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("SELECT camper_id, campsite_id, booking_date FROM Booking WHERE booking_date >= ?")) {
            ps.setDate(1, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int day = (int) ChronoUnit.DAYS.between(today, rs.getDate(3).toLocalDate());
                    grid.book(rs.getInt(2) - 1, day, rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Could not load bookings", e);
        }
    }

    @Override
    public int saveBooking(int camperId, int site, int day) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("INSERT INTO Booking (camper_id, campsite_id, booking_date) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, camperId);
            ps.setInt(2, site + 1);
            ps.setDate(3, Date.valueOf(LocalDate.now().plusDays(day)));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            return -1;
        } catch (SQLException e) {
            return -1;
        }
    }

    @Override
    public void setStatus(String status) throws StorageException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("UPDATE Booking SET status = ? WHERE booking_date >= ?")) {
            ps.setString(1, status);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Could not save status", e);
        }
    }
}
