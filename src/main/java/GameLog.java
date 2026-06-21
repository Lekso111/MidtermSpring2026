import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Centralized logging setup using {@code java.util.logging}.
 *
 * Logs are written to {@code logs/uno.log} so that diagnostic output does not
 * clutter the player-facing CLI (which uses {@code System.out}). Only the game
 * directory is referenced, so no sensitive or machine-specific paths are logged.
 */
public final class GameLog {

    private static volatile boolean configured = false;

    private GameLog() {
    }

    public static Logger get(Class<?> owner) {
        ensureConfigured();
        return Logger.getLogger(owner.getName());
    }

    private static synchronized void ensureConfigured() {
        if (configured) {
            return;
        }
        configured = true;

        Logger root = Logger.getLogger("");
        for (Handler handler : root.getHandlers()) {
            root.removeHandler(handler);
        }
        root.setLevel(Level.INFO);

        try {
            Path logDir = Paths.get("logs");
            Files.createDirectories(logDir);
            FileHandler fileHandler = new FileHandler(logDir.resolve("uno.log").toString(), true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.INFO);
            root.addHandler(fileHandler);
        } catch (IOException e) {
            // Fall back to console (stderr) so logging still works even if the
            // log file cannot be created. CLI gameplay output uses stdout.
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.INFO);
            root.addHandler(consoleHandler);
        }
    }
}
