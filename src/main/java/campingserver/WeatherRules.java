package campingserver;

public class WeatherRules {
    private static final double RAIN_LIMIT_HOURS = 2;
    private static final long DRY_RESET_MS = 10 * 60 * 1000L;

    private boolean paused;
    private boolean raining;
    private long rainStart;
    private long lastWet;
    private long lastUpdate;
    private String reason = "";
    private float temp;
    private float hum;
    private int rain = 4095;

    public synchronized boolean update(float t, float h, int r) {
        long now = System.currentTimeMillis();
        lastUpdate = now;
        temp = t;
        hum = h;
        rain = r;

        if (raining) {
            if (r > 3000) raining = false;
        } else if (r < 2500) {
            raining = true;
        }

        if (raining) {
            if (rainStart == 0) rainStart = now;
            lastWet = now;
        } else if (rainStart != 0 && now - lastWet > DRY_RESET_MS) {
            rainStart = 0;
        }

        boolean rainBlock = rainStart != 0 && now - rainStart >= (long) (RAIN_LIMIT_HOURS * 3600000L);
        boolean bad = t > 38 || t < 15 || h >= 85 || rainBlock;
        boolean good = t <= 36 && t >= 17 && h <= 80 && !rainBlock;

        if (!paused && bad) {
            paused = true;
            if (t > 38) reason = "Too hot";
            else if (t < 15) reason = "Too cold";
            else if (h >= 85) reason = "Too humid";
            else reason = "Rain for too long";
        } else if (paused && good) {
            paused = false;
            reason = "";
        }
        return paused;
    }

    public synchronized boolean isPaused() { return paused; }
    public synchronized String status() { return paused ? "PAUSED" : "ACTIVE"; }
    public synchronized String reason() { return reason; }
    public synchronized float temp() { return temp; }
    public synchronized float hum() { return hum; }
    public synchronized int rain() { return rain; }
    public synchronized long rainMinutes() {
        return rainStart == 0 ? 0 : (System.currentTimeMillis() - rainStart) / 60000;
    }
    public synchronized long ageSeconds() {
        return lastUpdate == 0 ? -1 : (System.currentTimeMillis() - lastUpdate) / 1000;
    }
}
