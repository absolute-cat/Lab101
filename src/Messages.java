import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Інтернаціоналізація: усі тексти інтерфейсу беруться з ResourceBundle.
 * Файли мов лежать у resources/location: messages.properties (українська, мова за замовчуванням),
 * messages_en.properties (English), messages_de.properties (Deutsch).
 */
public final class Messages {
    public static final String BASE_NAME = "location.messages";

    private static Locale locale = Locale.forLanguageTag("uk");
    private static ResourceBundle bundle = load(locale);

    private Messages() {
    }

    /** Змінює поточну мову інтерфейсу. */
    public static void setLocale(Locale newLocale) {
        bundle = load(newLocale);
        locale = newLocale;
    }

    public static Locale getLocale() {
        return locale;
    }

    /** Текст за ключем; якщо передано аргументи, підставляє їх у {0}, {1}... */
    public static String get(String key, Object... args) {
        String pattern = bundle.getString(key);
        if (args.length == 0) {
            return pattern;
        }
        Object[] text = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            text[i] = String.valueOf(args[i]);          // щоб числа не форматувались з роздільниками
        }
        return new MessageFormat(pattern, locale).format(text);
    }

    private static ResourceBundle load(Locale target) {
        // NoFallback: якщо потрібної мови немає, беремо базовий файл, а не мову операційної системи
        ResourceBundle.Control control =
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);
        try {
            return ResourceBundle.getBundle(BASE_NAME, target, control);
        } catch (MissingResourceException notOnClasspath) {
            // Папка resources не додана до classpath: шукаємо location/messages*.properties на диску
            ClassLoader loader = diskLoader();
            if (loader == null) {
                throw notOnClasspath;
            }
            return ResourceBundle.getBundle(BASE_NAME, target, loader, control);
        }
    }

    private static ClassLoader diskLoader() {
        for (String candidate : new String[]{"resources", "../resources", "Task_10/resources"}) {
            Path dir = Paths.get(candidate);
            if (Files.isDirectory(dir.resolve("location"))) {
                try {
                    return new URLClassLoader(new URL[]{dir.toUri().toURL()});
                } catch (MalformedURLException ignored) {
                    // пробуємо наступний шлях
                }
            }
        }
        return null;
    }
}
