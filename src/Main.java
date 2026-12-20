import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.net.MalformedURLException;
import java.io.PrintStream;
import java.io.StreamCorruptedException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Консольна програма до Task 10: меню з лаби №5 (I/O Streams) з доданими
 * логуванням (java.util.logging) та інтернаціоналізацією (ResourceBundle).
 * Пункт 8: вибір мови, пункт 9: налаштування логування.
 */
public class Main {
    private static final Logger log = AppLogger.get(Main.class);

    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private static final PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Мови інтерфейсу: коди для Locale та ключі з назвами мов у файлах ресурсів
    private static final String[] LANGUAGES = {"uk", "en", "de"};

    // Остання отримана статистика тегів: її можна зберегти у файл
    private static TagStatistics lastStats;

    public static void main(String[] args) {
        AppLogger.init();
        log.info("Програму запущено");
        try {
            run();
        } finally {
            log.info("Програму завершено");
            AppLogger.shutdown();
        }
    }

    private static void run() {
        while (true) {
            printMenu();
            int choice = readInt(Messages.get("menu.prompt"), 0, 9);
            log.fine("Вибрано пункт меню " + choice);
            try {
                switch (choice) {
                    case 1 -> findMaxWordsLine();
                    case 2 -> encryptFile();
                    case 3 -> decryptFile();
                    case 4 -> encryptText();
                    case 5 -> countTags();
                    case 6 -> saveStats();
                    case 7 -> loadStats();
                    case 8 -> chooseLanguage();
                    case 9 -> logSettings();
                    case 0 -> {
                        out.println(Messages.get("bye"));
                        return;
                    }
                    default -> { }
                }
            } catch (FileNotFoundException e) {
                log.log(Level.WARNING, "Файл не знайдено або немає доступу: " + e.getMessage());
                out.println(Messages.get("error.filenotfound", e.getMessage()));
            } catch (MalformedURLException e) {
                log.log(Level.WARNING, "Некоректний URL: " + e.getMessage());
                out.println(Messages.get("error.url", e.getMessage()));
            } catch (InvalidClassException | StreamCorruptedException e) {
                log.log(Level.WARNING, "Файл не містить збереженої статистики тегів", e);
                out.println(Messages.get("error.corrupt"));
            } catch (ClassNotFoundException e) {
                log.log(Level.SEVERE, "Невідомий тип об'єкта у файлі", e);
                out.println(Messages.get("error.class"));
            } catch (IOException e) {
                log.log(Level.SEVERE, "Помилка вводу-виводу", e);
                out.println(Messages.get("error.io", e.getMessage()));
            } catch (RuntimeException e) {
                log.log(Level.SEVERE, "Неочікувана помилка", e);
                out.println(Messages.get("error.unexpected", e, AppLogger.LOG_FILE));
            }
        }
    }

    private static void printMenu() {
        out.println();
        out.println(Messages.get("menu.title"));
        for (int i = 1; i <= 9; i++) {
            out.println(i + " - " + Messages.get("menu." + i));
        }
        out.println("0 - " + Messages.get("menu.0"));
    }

    // ---------- завдання 1 (лаба 5) ----------

    private static void findMaxWordsLine() throws IOException {
        String path = readNonEmpty(Messages.get("prompt.path"));
        List<String> lines = FileManager.readLines(path);
        MaxWordsLineFinder.Result result = MaxWordsLineFinder.find(lines);
        if (result == null) {
            out.println(Messages.get("maxline.none"));
            return;
        }
        out.println(Messages.get("maxline.count", lines.size()));
        out.println(Messages.get("maxline.result", result.lineNumber(), result.wordCount()));
        out.println(result.line());
    }

    // ---------- завдання 3 (лаба 5) ----------

    private static void encryptFile() throws IOException {
        String source = readNonEmpty(Messages.get("prompt.enc.source"));
        String target = readNonEmpty(Messages.get("prompt.enc.target"));
        char key = readKey();
        Cipher.encryptFile(source, target, key);
        out.println(Messages.get("file.encrypted", target));
    }

    private static void decryptFile() throws IOException {
        String source = readNonEmpty(Messages.get("prompt.dec.source"));
        String target = readNonEmpty(Messages.get("prompt.dec.target"));
        char key = readKey();
        Cipher.decryptFile(source, target, key);
        out.println(Messages.get("file.decrypted", target));
    }

    private static void encryptText() throws IOException {
        String text = readNonEmpty(Messages.get("prompt.text"));
        char key = readKey();
        String encrypted = Cipher.encrypt(text, key);
        out.println(Messages.get("text.encrypted", encrypted));
        out.println(Messages.get("text.decrypted", Cipher.decrypt(encrypted, key)));
    }

    // ---------- завдання 4 (лаба 5) ----------

    private static void countTags() throws IOException {
        String url = readNonEmpty(Messages.get("prompt.url"));
        out.println(Messages.get("tags.loading"));
        lastStats = TagCounter.countFromUrl(url);
        printStats(lastStats);
    }

    private static void saveStats() throws IOException {
        if (lastStats == null) {
            log.warning("Збереження статистики неможливе: статистики ще немає");
            out.println(Messages.get("stats.first"));
            return;
        }
        String path = readNonEmpty(Messages.get("prompt.save"));
        FileManager.saveObject(lastStats, path);
        out.println(Messages.get("stats.saved", path));
    }

    private static void loadStats() throws IOException, ClassNotFoundException {
        String path = readNonEmpty(Messages.get("prompt.load"));
        lastStats = FileManager.loadObject(path, TagStatistics.class);
        out.println(Messages.get("stats.loaded"));
        printStats(lastStats);
    }

    private static void printStats(TagStatistics stats) {
        out.println();
        out.println(Messages.get("tags.page", stats.getUrl(), stats.getCreatedAt().format(TIME_FORMAT)));
        if (stats.getCounts().isEmpty()) {
            out.println(Messages.get("tags.none"));
            return;
        }
        out.println(Messages.get("tags.summary", stats.getCounts().size(), stats.getTotalTags()));
        out.println();
        out.println(Messages.get("tags.by.name"));
        printEntries(stats.sortedByName());
        out.println();
        out.println(Messages.get("tags.by.freq"));
        printEntries(stats.sortedByFrequency());
    }

    private static void printEntries(List<Map.Entry<String, Integer>> entries) {
        for (Map.Entry<String, Integer> e : entries) {
            out.printf("  %-12s %5d%n", e.getKey(), e.getValue());
        }
    }

    // ---------- Task 10.3: вибір мови ----------

    private static void chooseLanguage() {
        out.println();
        out.println(Messages.get("lang.title"));
        out.println(Messages.get("lang.current", languageName(Messages.getLocale().getLanguage())));
        for (int i = 0; i < LANGUAGES.length; i++) {
            out.println((i + 1) + " - " + languageName(LANGUAGES[i]));
        }
        int choice = readInt(Messages.get("lang.prompt"), 0, LANGUAGES.length);
        if (choice == 0) {
            return;
        }
        Messages.setLocale(Locale.forLanguageTag(LANGUAGES[choice - 1]));
        log.info("Мову інтерфейсу змінено на " + LANGUAGES[choice - 1]);
        out.println(Messages.get("lang.changed", languageName(LANGUAGES[choice - 1])));
    }

    private static String languageName(String code) {
        return Messages.get("lang." + code);
    }

    // ---------- Task 10.2: налаштування логування ----------

    private static void logSettings() {
        while (true) {
            out.println();
            out.println(Messages.get("log.title"));
            out.println(Messages.get("log.current", AppLogger.getLoggerLevel(),
                    AppLogger.getConsoleLevel(), AppLogger.getFileLevel()));
            for (int i = 1; i <= 5; i++) {
                out.println(i + " - " + Messages.get("log.menu." + i));
            }
            out.println("0 - " + Messages.get("log.menu.0"));
            int choice = readInt(Messages.get("menu.prompt"), 0, 5);
            switch (choice) {
                case 1 -> {
                    Level level = readLevel();
                    AppLogger.setLoggerLevel(level);
                    log.info("Рівень логера змінено на " + level);
                    out.println(Messages.get("log.changed", level));
                }
                case 2 -> {
                    Level level = readLevel();
                    AppLogger.setConsoleLevel(level);
                    log.info("Рівень консольного виводу змінено на " + level);
                    out.println(Messages.get("log.changed", level));
                }
                case 3 -> {
                    Level level = readLevel();
                    AppLogger.setFileLevel(level);
                    log.info("Рівень виводу у файл змінено на " + level);
                    out.println(Messages.get("log.changed", level));
                }
                case 4 -> sendTestMessages();
                case 5 -> {
                    AppLogger.resetLevels();
                    log.info("Відновлено типові рівні логування");
                    out.println(Messages.get("log.reset", AppLogger.getLoggerLevel(),
                            AppLogger.getConsoleLevel(), AppLogger.getFileLevel()));
                }
                default -> {
                    return;
                }
            }
        }
    }

    private static Level readLevel() {
        out.println(Messages.get("log.level.prompt"));
        for (int i = 0; i < AppLogger.LEVELS.size(); i++) {
            out.println((i + 1) + " - " + AppLogger.LEVELS.get(i));
        }
        int choice = readInt(Messages.get("menu.prompt"), 1, AppLogger.LEVELS.size());
        return AppLogger.LEVELS.get(choice - 1);
    }

    /** По одному повідомленню кожного рівня: видно, які з них дійшли до консолі та до файлу. */
    private static void sendTestMessages() {
        out.println(Messages.get("log.test.start"));
        for (Level level : List.of(Level.FINEST, Level.FINE, Level.INFO, Level.WARNING, Level.SEVERE)) {
            log.log(level, "Тестове повідомлення рівня " + level);
        }
        out.println(Messages.get("log.test.done", AppLogger.LOG_FILE));
    }

    // ---------- введення з перевіркою ----------

    private static String readLine(String prompt) {
        out.print(prompt);
        if (!scanner.hasNextLine()) {
            out.println();
            out.println(Messages.get("input.ended"));
            log.info("Введення завершено, вихід з програми");
            AppLogger.shutdown();
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            log.warning("Користувач ввів порожнє значення");
            out.println(Messages.get("error.empty"));
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            String value = readLine(prompt);
            try {
                int number = Integer.parseInt(value);
                if (number < min || number > max) {
                    throw new IllegalArgumentException();
                }
                return number;
            } catch (IllegalArgumentException e) {     // NumberFormatException теж сюди потрапляє
                log.warning("Некоректне число \"" + value + "\", очікувалось від " + min + " до " + max);
                out.println(Messages.get("error.int", min, max));
            }
        }
    }

    private static char readKey() {
        while (true) {
            String value = readLine(Messages.get("prompt.key"));
            if (value.length() == 1) {
                return value.charAt(0);
            }
            log.warning("Некоректний ключ: потрібен рівно один символ");   // сам ключ не логуємо
            out.println(Messages.get("error.key"));
        }
    }
}
