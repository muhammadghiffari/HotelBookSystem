package com.roombooking.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class DateUtil {
    public static final DateTimeFormatter DATE_FMT     = DateTimeFormatter.ofPattern("dd MMM yyyy");
    public static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private DateUtil() {}

    public static String format(LocalDate d)        { return d != null ? d.format(DATE_FMT) : "-"; }
    public static String format(LocalDateTime dt)   { return dt != null ? dt.format(DATETIME_FMT) : "-"; }
}