import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Завдання 1: зміна значення рядка за допомогою рефлексії
 * (доступ до закритого поля value класу String).
 *
 * Рядок створюється двома способами: як строковий літерал (нове значення задано програмно)
 * і як рядок, введений з клавіатури (нове значення теж вводиться з клавіатури).
 * Рядок виводиться до зміни і після.
 *
 * У Java 8 поле має вигляд char[] value. Починаючи з Java 9 (compact strings) воно стало
 * byte[] value і з'явилося поле coder (0 = LATIN1, 1 = UTF16). Програма працює в обох випадках.
 * Java 9+ забороняє доступ до закритих полів java.base, тому потрібен параметр
 * --add-opens java.base/java.lang=ALL-UNNAMED; якщо його немає, програма сама
 * перезапускає себе в новому процесі JVM з цим параметром.
 */
public class ReflectionDemo {
    private static final PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    public static void main(String[] args) {
        if (!isJavaLangOpen() && relaunchWithAddOpens()) {
            return;                                    // уся робота виконана в дочірньому процесі
        }
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        // ---------- 1. Рядок-літерал, нове значення задано програмно ----------
        out.println("=== 1. Рядок-літерал ===");
        String literal = "Hello, Reflection!";
        out.println("До зміни:    " + literal);
        if (!replaceValue(literal, "Changed via reflection")) {
            return;
        }
        out.println("Після зміни: " + literal);
        // Літерали зберігаються в пулі рядків, тому той самий літерал в іншому місці теж змінився
        out.println("Той самий літерал в іншому місці коду: " + sameLiteral());

        // ---------- 2. Рядок з клавіатури, нове значення теж з клавіатури ----------
        out.println();
        out.println("=== 2. Рядок з клавіатури ===");
        out.print("Введіть рядок: ");
        String typed = scanner.hasNextLine() ? scanner.nextLine() : "";
        out.print("Введіть нове значення: ");
        String replacement = scanner.hasNextLine() ? scanner.nextLine() : "";
        out.println("До зміни:    " + typed);
        if (!replaceValue(typed, replacement)) {
            return;
        }
        out.println("Після зміни: " + typed);
    }

    /** Той самий літерал, що й у main (в пулі рядків це один об'єкт). */
    private static String sameLiteral() {
        return "Hello, Reflection!";
    }

    /**
     * Підміняє внутрішній масив рядка target вмістом рядка newValue.
     *
     * @return true, якщо підміна вдалася
     */
    static boolean replaceValue(String target, String newValue) {
        try {
            Field value = String.class.getDeclaredField("value");
            value.setAccessible(true);                         // вимикаємо перевірку private
            out.println("   [String.value має тип " + value.getType().getSimpleName() + "]");

            Object source = value.get(newValue);
            Object copy = source instanceof char[] chars ? chars.clone() : ((byte[]) source).clone();

            if (value.getType() == byte[].class) {             // Java 9+: разом з масивом змінюємо кодування
                Field coder = String.class.getDeclaredField("coder");
                coder.setAccessible(true);
                coder.setByte(target, coder.getByte(newValue));
            }
            value.set(target, copy);
            resetHash(target);                                 // кеш hashCode став недійсним
            return true;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            out.println("Не вдалося змінити рядок: " + e);
            return false;
        } catch (RuntimeException e) {                         // InaccessibleObjectException (модулі Java 9+)
            out.println("Немає доступу до String.value: " + e.getMessage());
            out.println("Запустіть програму з параметром JVM: --add-opens java.base/java.lang=ALL-UNNAMED");
            return false;
        }
    }

    private static void resetHash(String target) throws IllegalAccessException {
        try {
            Field hash = String.class.getDeclaredField("hash");
            hash.setAccessible(true);
            hash.setInt(target, 0);
        } catch (NoSuchFieldException ignored) {
            // поля немає, нічого скидати
        }
        try {
            Field hashIsZero = String.class.getDeclaredField("hashIsZero");   // з Java 13
            hashIsZero.setAccessible(true);
            hashIsZero.setBoolean(target, false);
        } catch (NoSuchFieldException ignored) {
            // у старіших версіях цього поля немає
        }
    }

    private static boolean isJavaLangOpen() {
        return String.class.getModule().isOpen("java.lang", ReflectionDemo.class.getModule());
    }

    /** Запускає цю ж програму в новому процесі з --add-opens (ввід і вивід спільні). */
    private static boolean relaunchWithAddOpens() {
        try {
            List<String> command = new ArrayList<>();
            command.add(Paths.get(System.getProperty("java.home"), "bin", "java").toString());
            command.add("-Dfile.encoding=UTF-8");
            command.add("-Dstdout.encoding=UTF-8");
            command.add("--add-opens");
            command.add("java.base/java.lang=ALL-UNNAMED");
            command.add("-cp");
            command.add(System.getProperty("java.class.path"));
            command.add(ReflectionDemo.class.getName());
            new ProcessBuilder(command).inheritIO().start().waitFor();
            return true;
        } catch (IOException e) {
            return false;                                      // покажемо підказку з параметром
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return true;
        }
    }
}
