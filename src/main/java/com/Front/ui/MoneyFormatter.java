package com.Front.ui;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** BigDecimal -> "$123.50". The locale is the only thing to change for another currency. */
public final class MoneyFormatter {
    private static final NumberFormat FORMAT = NumberFormat.getCurrencyInstance(Locale.CANADA);

    private MoneyFormatter() {}

    public static String format(BigDecimal amount) { return FORMAT.format(amount); }
}