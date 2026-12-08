package campingserver;

public class BookingException extends Exception {
    private final int code;
    private final String error;

    public BookingException(int code, String error) {
        super(error);
        this.code = code;
        this.error = error;
    }

    public int getCode() {
        return code;
    }

    public String getError() {
        return error;
    }
}
