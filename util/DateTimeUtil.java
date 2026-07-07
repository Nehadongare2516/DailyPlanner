package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtil {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static String format(LocalDateTime dt) {
        return dt.format(FORMATTER);
    }

    public static LocalDateTime parse(String s) {
        return LocalDateTime.parse(s, FORMATTER);
    }

    public static String displayDate(LocalDateTime now) {
        return now.format(DISPLAY_DATE);
    }

    public static String displayTime(LocalDateTime now) {
        return now.format(DISPLAY_TIME);
    }
}

