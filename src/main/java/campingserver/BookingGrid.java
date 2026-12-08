package campingserver;

public class BookingGrid implements Reservable {
    public static final int SITES = 8;
    public static final int DAYS = 7;

    private final int[][] grid = new int[SITES][DAYS];

    @Override
    public boolean isFree(int site, int day) {
        return valid(site, day) && grid[site][day] == 0;
    }

    @Override
    public boolean book(int site, int day, int camperId) {
        if (!isFree(site, day)) return false;
        grid[site][day] = camperId;
        return true;
    }

    @Override
    public boolean cancel(int site, int day) {
        if (!valid(site, day)) return false;
        grid[site][day] = 0;
        return true;
    }

    public int getCamper(int site, int day) {
        return valid(site, day) ? grid[site][day] : -1;
    }

    private boolean valid(int site, int day) {
        return site >= 0 && site < SITES && day >= 0 && day < DAYS;
    }
}
