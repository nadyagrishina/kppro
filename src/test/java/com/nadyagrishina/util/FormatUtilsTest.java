package com.nadyagrishina.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatUtilsTest {
    private final FormatUtils format = new FormatUtils();

    @Test
    void formatsCzechCrowns() {
        String price = format.money(new BigDecimal("2685"));
        assertEquals("2 685,00 Kč", price.replace('\u00a0', ' ').replace('\u202f', ' '));
    }

    @Test
    void convertsToPragueTimeInWinterAndSummer() {
        assertEquals("24.12.2026 11:43", format.date(OffsetDateTime.parse("2026-12-24T10:43Z")));
        assertEquals("01.07.2026 00:30", format.date(OffsetDateTime.parse("2026-06-30T22:30Z")));
    }

    @Test
    void formatsRevenueShareIncludingEmptyMonths() {
        assertEquals("61,2 %", format.share(new BigDecimal("1642"), new BigDecimal("2685")));
        assertEquals("0,0 %", format.share(BigDecimal.ZERO, BigDecimal.ZERO));
    }
}
