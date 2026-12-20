import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;

/**
 * Система логування на базі java.util.logging.
 *
 * <pre>
 *  логер "iostreams" (рівень FINE) --+--> консольний обробник (рівень WARNING) -> System.out
 *                                    +--> файловий обробник  (рівень FINE)    -> logs/app.log
 * </pre>
 * Повідомлення проходить дві перевірки: спочатку рівень логера, потім рівень обробника.
 * Тому з типовими налаштуваннями FINEST не потрапляє нікуди, FINE та INFO лише у файл,
 * а WARNING та SEVERE і в консоль, і у файл.
 */
public final class AppLogger {
    public static final String ROOT_NAME = "iostreams";
    public static final Path LOG_FILE = Paths.get("logs", "app.log");

    public static final Level DEFAULT_LOGGER_LEVEL = Level.FINE;
    public static final Level DEFAULT_CONSOLE_LEVEL = Level.WARNING;
    public static final Level DEFAULT_FILE_LEVEL = Level.FINE;

    /** Рівні, які пропонує меню налаштувань (від найдетальнішого до вимкненого). */
    public static final List<Level> LEVELS =
            List.of(Level.FINEST, Level.FINE, Level.INFO, Level.WARNING, Level.SEVERE, Level.OFF);

    private static final Logger root = Logger.getLogger(ROOT_NAME);
    private static Handler consoleHandler;
    private static Handler fileHandler;

    private AppLogger() {
    }

    /** Налаштовує логер і обробники. Викликається один раз на початку main. */
    public static void init() {
        root.setUseParentHandlers(false);              // не дублювати у стандартний консольний обробник
        root.setLevel(DEFAULT_LOGGER_LEVEL);

        consoleHandler = new ConsoleOutHandler();
        consoleHandler.setLevel(DEFAULT_CONSOLE_LEVEL);
        consoleHandler.setFormatter(new LogFormatter(false));
        root.addHandler(consoleHandler);

        try {
            Files.createDirectories(LOG_FILE.getParent());
            fileHandler = new FileHandler(LOG_FILE.toString(), true);   // true: дописувати в кінець файлу
            fileHandler.setEncoding(StandardCharsets.UTF_8.name());
            fileHandler.setLevel(DEFAULT_FILE_LEVEL);
            fileHandler.setFormatter(new LogFormatter(true));
            root.addHandler(fileHandler);
        } catch (IOException | SecurityException e) {
            root.log(Level.WARNING, "Не вдалося відкрити файл логу " + LOG_FILE + ", працюємо лише з консоллю", e);
        }
    }

    /** Логер класу: усі вони нащадки "iostreams" і успадковують його рівень та обробники. */
    public static Logger get(Class<?> type) {
        return Logger.getLogger(ROOT_NAME + "." + type.getSimpleName());
    }

    // ---- керування рівнями (меню "Налаштування логування") ----

    public static Level getLoggerLevel() {
        return root.getLevel();
    }

    public static Level getConsoleLevel() {
        return consoleHandler.getLevel();
    }

    public static Level getFileLevel() {
        return fileHandler == null ? Level.OFF : fileHandler.getLevel();
    }

    public static void setLoggerLevel(Level level) {
        root.setLevel(level);
    }

    public static void setConsoleLevel(Level level) {
        consoleHandler.setLevel(level);
    }

    public static void setFileLevel(Level level) {
        if (fileHandler != null) {
            fileHandler.setLevel(level);
        }
    }

    public static void resetLevels() {
        setLoggerLevel(DEFAULT_LOGGER_LEVEL);
        setConsoleLevel(DEFAULT_CONSOLE_LEVEL);
        setFileLevel(DEFAULT_FILE_LEVEL);
    }

    /** Закриває файл логу наприкінці роботи програми. */
    public static void shutdown() {
        if (fileHandler != null) {
            fileHandler.close();
        }
    }

    /** Консольний обробник: пише в System.out (UTF-8) і одразу скидає буфер. */
    private static final class ConsoleOutHandler extends StreamHandler {
        ConsoleOutHandler() {
            super(System.out, new LogFormatter(false));
            try {
                setEncoding(StandardCharsets.UTF_8.name());
            } catch (IOException ignored) {
                // залишається кодування за замовчуванням
            }
        }

        @Override
        public synchronized void publish(LogRecord record) {
            super.publish(record);
            flush();
        }

        @Override
        public void close() {
            flush();                                   // System.out не закриваємо
        }
    }
}
