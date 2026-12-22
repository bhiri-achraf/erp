package com.erp.erp.common.text;

import java.util.Locale;

public final class Texts {
    private Texts() {}

    // an empty field is "nothing", not ""
    public static String textOrNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }

    public static String upperOrNull(String text) {
        String clean = textOrNull(text);
        return clean == null ? null : clean.toUpperCase(Locale.ROOT);
    }
}
