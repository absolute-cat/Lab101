import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.logging.Logger;

/**
 * Завдання 3: шифрування і дешифрування символьного потоку
 * за допомогою EncryptingWriter (FilterWriter) і DecryptingReader (FilterReader).
 * Ключ у журнал не записується.
 */
public final class Cipher {
    private static final Logger log = AppLogger.get(Cipher.class);
    private static final int BUFFER_SIZE = 1024;

    private Cipher() {
    }

    /** Шифрування: читає символи з in і записує зашифровані в out. */
    public static void encrypt(Reader in, Writer out, char key) throws IOException {
        copy(in, new EncryptingWriter(out, key));
    }

    /** Дешифрування: читає зашифровані символи з in і записує розшифровані в out. */
    public static void decrypt(Reader in, Writer out, char key) throws IOException {
        copy(new DecryptingReader(in, key), out);
    }

    /** Шифрування файлу source у файл target. */
    public static void encryptFile(String source, String target, char key) throws IOException {
        log.info("Шифрування файлу " + source + " -> " + target);
        try (Reader in = FileManager.openReader(source); Writer out = FileManager.openWriter(target)) {
            encrypt(in, out, key);
        }
    }

    /** Дешифрування файлу source у файл target. */
    public static void decryptFile(String source, String target, char key) throws IOException {
        log.info("Розшифрування файлу " + source + " -> " + target);
        try (Reader in = FileManager.openReader(source); Writer out = FileManager.openWriter(target)) {
            decrypt(in, out, key);
        }
    }

    /** Шифрування рядка (для демонстрації в консолі). */
    public static String encrypt(String text, char key) throws IOException {
        log.fine("Шифрування рядка довжиною " + text.length());
        StringWriter out = new StringWriter();
        encrypt(new StringReader(text), out, key);
        return out.toString();
    }

    /** Дешифрування рядка (для демонстрації в консолі). */
    public static String decrypt(String text, char key) throws IOException {
        log.fine("Розшифрування рядка довжиною " + text.length());
        StringWriter out = new StringWriter();
        decrypt(new StringReader(text), out, key);
        return out.toString();
    }

    private static void copy(Reader in, Writer out) throws IOException {
        char[] buffer = new char[BUFFER_SIZE];
        int n;
        long total = 0;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
            total += n;
            log.finest("Оброблено блок із " + n + " символів, усього " + total);
        }
        out.flush();
        log.fine("Оброблено символів: " + total);
    }
}
