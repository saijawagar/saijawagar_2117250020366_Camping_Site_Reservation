package campingserver;

public class SixPersonSite extends Site {
    public SixPersonSite(int id) {
        super(id);
    }

    @Override
    public int capacity() {
        return 6;
    }

    @Override
    public String type() {
        return "6-person";
    }
}
