package campingserver;

public class FourPersonSite extends Site {
    public FourPersonSite(int id) {
        super(id);
    }

    @Override
    public int capacity() {
        return 4;
    }

    @Override
    public String type() {
        return "4-person";
    }
}
