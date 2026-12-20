import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Завдання 4: підрахунок частоти тегів на сторінці за URL.
 * Рахуються відкривальні теги (&lt;div&gt;, &lt;a href=...&gt;, &lt;br/&gt;); закривальні &lt;/div&gt;,
 * коментарі та &lt;!DOCTYPE&gt; не враховуються. Назви тегів зводяться до нижнього регістру.
 */
public final class TagCounter {
    private static final Logger log = AppLogger.get(TagCounter.class);
    private static final Pattern OPEN_TAG = Pattern.compile("<([a-zA-Z][a-zA-Z0-9-]*)");
    private static final Pattern COMMENT = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
    private static final int TIMEOUT_MS = 10_000;

    private TagCounter() {
    }

    /** Завантажує сторінку за адресою url і рахує теги. */
    public static TagStatistics countFromUrl(String url) throws IOException {
        log.info("Завантаження сторінки " + url);
        URL address;
        try {
            address = URI.create(url).toURL();
        } catch (IllegalArgumentException e) {
            throw new MalformedURLException(url);
        }
        URLConnection connection = address.openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        try (Reader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
            log.fine("З'єднання встановлено, читаю відповідь");
            TagStatistics stats = new TagStatistics(url, count(reader));
            log.info("Знайдено тегів: різних " + stats.getCounts().size() + ", усього " + stats.getTotalTags());
            return stats;
        }
    }

    /** Рахує теги в HTML, прочитаному з символьного потоку. */
    public static Map<String, Integer> count(Reader reader) throws IOException {
        StringBuilder html = new StringBuilder();
        try (BufferedReader in = new BufferedReader(reader)) {
            char[] buffer = new char[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                html.append(buffer, 0, n);
                log.finest("Прочитано блок із " + n + " символів");
            }
        }
        log.fine("Отримано HTML довжиною " + html.length() + " символів");
        String text = COMMENT.matcher(html).replaceAll("");
        Map<String, Integer> counts = new HashMap<>();
        Matcher matcher = OPEN_TAG.matcher(text);
        while (matcher.find()) {
            String tag = matcher.group(1).toLowerCase(Locale.ROOT);
            counts.merge(tag, 1, Integer::sum);
        }
        return counts;
    }
}
