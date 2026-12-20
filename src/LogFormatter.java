import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

/**
 * Формат запису логу: "2026-12-19 21:30:05 WARNING [Main] повідомлення".
 * У файл додається повний stack trace винятку, у консоль лише його короткий опис.
 */
public class LogFormatter extends Formatter {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final boolean withStackTrace;

    public LogFormatter(boolean withStackTrace) {
        this.withStackTrace = withStackTrace;
    }

    @Override
    public String format(LogRecord record) {
        LocalDateTime time = LocalDateTime.ofInstant(record.getInstant(), ZoneId.systemDefault());
        String source = record.getLoggerName() == null ? "" : record.getLoggerName();
        int dot = source.lastIndexOf('.');
        if (dot >= 0) {
            source = source.substring(dot + 1);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s %-7s [%s] %s", TIME.format(time), record.getLevel().getName(),
                source, formatMessage(record)));
        Throwable error = record.getThrown();
        if (error != null) {
            if (withStackTrace) {
                StringWriter trace = new StringWriter();
                error.printStackTrace(new PrintWriter(trace));
                sb.append(System.lineSeparator()).append(trace.toString().stripTrailing());
            } else {
                sb.append(" (").append(error.getClass().getSimpleName()).append(": ")
                        .append(error.getMessage()).append(')');
            }
        }
        return sb.append(System.lineSeparator()).toString();
    }
}
