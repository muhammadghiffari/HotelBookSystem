package com.roombooking.util;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class DateUtilTest {

    @Test
    void testFormatLocalDate() {
        LocalDate date = LocalDate.of(2024, 5, 20);
        assertEquals("20 May 2024", DateUtil.format(date));
    }

    @Test
    void testFormatLocalDateNull() {
        assertEquals("-", DateUtil.format((LocalDate) null));
    }

    @Test
    void testFormatLocalDateTime() {
        LocalDateTime dateTime = LocalDateTime.of(2024, 5, 20, 14, 30);
        assertEquals("20 May 2024 14:30", DateUtil.format(dateTime));
    }

    @Test
    void testFormatLocalDateTimeNull() {
        assertEquals("-", DateUtil.format((LocalDateTime) null));
    }
}
