import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Serializable;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Уся робота з файлами: читання рядків, відкриття символьних потоків
 * і збереження / читання об'єктів через об'єктні потоки (серіалізація за замовчуванням).
 * Хід роботи фіксується в журналі.
 */
public final class FileManager {
    private static final Logger log = AppLogger.get(FileManager.class);

    private FileManager() {
    }

    /** Читає всі рядки текстового файлу (UTF-8). */
    public static List<String> readLines(String path) throws IOException {
        log.fine("Відкриваю файл для читання: " + path);
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(openReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        log.info("Прочитано рядків: " + lines.size() + " (файл " + path + ")");
        return lines;
    }

    /** Символьний потік для читання файлу в UTF-8. */
    public static Reader openReader(String path) throws IOException {
        log.fine("Відкриваю символьний потік читання: " + path);
        return new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8);
    }

    /** Символьний потік для запису у файл в UTF-8. */
    public static Writer openWriter(String path) throws IOException {
        log.fine("Відкриваю символьний потік запису: " + path);
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(path), StandardCharsets.UTF_8));
    }

    /** Зберігає об'єкт у файл за допомогою ObjectOutputStream. */
    public static void saveObject(Serializable object, String path) throws IOException {
        log.info("Зберігаю об'єкт " + object.getClass().getSimpleName() + " у файл " + path);
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(object);
        }
        log.fine("Об'єкт записано");
    }

    /** Читає об'єкт заданого типу з файлу за допомогою ObjectInputStream. */
    public static <T> T loadObject(String path, Class<T> type) throws IOException, ClassNotFoundException {
        log.info("Читаю об'єкт " + type.getSimpleName() + " з файлу " + path);
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            Object object = in.readObject();
            if (!type.isInstance(object)) {
                throw new IOException("Файл містить об'єкт іншого типу: " + object.getClass().getSimpleName());
            }
            log.fine("Об'єкт прочитано");
            return type.cast(object);
        }
    }
}
