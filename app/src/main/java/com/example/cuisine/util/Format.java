package com.example.cuisine.util;

import java.util.Locale;

public final class Format {
    private Format() {}
    public static String price(double value) { return String.format(Locale.FRANCE, "%.2f €", value); }
    public static String distance(double km) { return String.format(Locale.FRANCE, "%.1f km", km); }
}
