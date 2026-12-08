package campingserver;

public abstract class Site {
    private final int id;

    public Site(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public abstract int capacity();

    public abstract String type();

    public String toJson() {
        return "{\"id\":" + id + ",\"type\":\"" + type() + "\",\"capacity\":" + capacity() + "}";
    }

    public static Site create(int id) {
        if (id <= 2) return new TwoPersonSite(id);
        if (id <= 5) return new FourPersonSite(id);
        return new SixPersonSite(id);
    }
}
