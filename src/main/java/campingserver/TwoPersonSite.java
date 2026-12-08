package campingserver;

public class TwoPersonSite extends Site {
    public TwoPersonSite(int id) {
        super(id);
    }

    @Override
    public int capacity() {
        return 2;
    }

    @Override
    public String type() {
        return "2-person";
    }
}
