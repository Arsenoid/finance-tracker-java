package io;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

final class MoneyFormat {
    private MoneyFormat() {
    }

    static String grouped(BigDecimal value) {
        return format("#,##0.0", value);
    }

    static String plain(BigDecimal value) {
        return format("0.0", value);
    }

    private static String format(String pattern, BigDecimal value) {
        DecimalFormat format = new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.US));
        format.setRoundingMode(RoundingMode.HALF_UP);
        format.setGroupingUsed(pattern.indexOf(',') >= 0);
        return format.format(value);
    }
}
