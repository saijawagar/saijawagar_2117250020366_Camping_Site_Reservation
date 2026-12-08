package campingserver;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class BookingLog {
    private final File file;

    public BookingLog(String path) {
        file = new File(path);
        File folder = file.getParentFile();
        if (folder != null) folder.mkdirs();
    }

    public synchronized void add(String text) {
        try (FileWriter writer = new FileWriter(file, true)) {
            writer.write(LocalDateTime.now() + " " + text + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Could not write the log file");
        }
    }
}
