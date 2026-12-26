package com.nadyagrishina.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component("format")
public class FormatUtils {
    private static final Locale CZECH = Locale.forLanguageTag("cs-CZ");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter
            .ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.of("Europe/Prague"));

    public String money(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(CZECH).format(value);
    }

    public String date(OffsetDateTime date) {
        return DATE_TIME.format(date);
    }

    public String share(BigDecimal amount, BigDecimal total) {
        double ratio = total.signum() == 0 ? 0 : amount.doubleValue() / total.doubleValue();
        return String.format(CZECH, "%.1f %%", ratio * 100);
    }
}
