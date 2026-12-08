package campingserver;

public interface Reservable {
    boolean isFree(int site, int day);

    boolean book(int site, int day, int camperId);

    boolean cancel(int site, int day);
}
