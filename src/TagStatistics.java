import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Результат підрахунку тегів на сторінці. Серіалізується за замовчуванням,
 * тому його можна зберегти у файл і прочитати через об'єктні потоки.
 */
public class TagStatistics implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String url;
    private final LocalDateTime createdAt;
    private final TreeMap<String, Integer> counts;

    public TagStatistics(String url, Map<String, Integer> counts) {
        this.url = url;
        this.createdAt = LocalDateTime.now();
        this.counts = new TreeMap<>(counts);
    }

    public String getUrl() {
        return url;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public int getTotalTags() {
        int total = 0;
        for (int count : counts.values()) {
            total += count;
        }
        return total;
    }

    /** а) Теги в лексикографічному порядку. */
    public List<Map.Entry<String, Integer>> sortedByName() {
        return new ArrayList<>(counts.entrySet());   // TreeMap уже впорядкований за ключем
    }

    /** б) Теги в порядку зростання частоти (при однаковій частоті — за назвою). */
    public List<Map.Entry<String, Integer>> sortedByFrequency() {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()));
        return list;
    }

    public Map<String, Integer> getCounts() {
        return Collections.unmodifiableMap(counts);
    }
}
