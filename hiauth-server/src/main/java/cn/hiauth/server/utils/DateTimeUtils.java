package cn.hiauth.server.utils;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtils {

    public static String format(OffsetDateTime time) {
        if (time == null) {
            return "";
        }
        return time.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

}
