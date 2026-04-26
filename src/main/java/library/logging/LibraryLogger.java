package library.logging;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple logging facade that writes to both stdout and a log file.
 * Follows the SRP — single responsibility of recording events.
 * In production this would wrap SLF4J/Logback.
 */
public class LibraryLogger {

    private static final String LOG_FILE = "library.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String className;

    private LibraryLogger(String className) {
        this.className = className;
    }

    public static LibraryLogger getLogger(Class<?> clazz) {
        return new LibraryLogger(clazz.getSimpleName());
    }

    public void info(String message) {
        log("INFO", message);
    }

    public void warn(String message) {
        log("WARN", message);
    }

    public void error(String message) {
        log("ERROR", message);
    }

    public void error(String message, Throwable t) {
        log("ERROR", message + " | " + t.getMessage());
    }

    private void log(String level, String message) {
        String entry = String.format("[%s] [%s] [%s] %s",
                LocalDateTime.now().format(FORMATTER), level, className, message);
        // Write to log file
        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            pw.println(entry);
        } catch (IOException ignored) {
            // If file logging fails, at least write to stderr
            System.err.println("LOG-FILE-ERROR: " + entry);
        }
    }
}
