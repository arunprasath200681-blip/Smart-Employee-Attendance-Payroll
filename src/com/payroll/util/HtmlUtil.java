package com.payroll.util;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

public final class HtmlUtil {
    private HtmlUtil() {
    }

    public static String esc(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#x27;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String monthName(int month) {
        if (month < 1 || month > 12) {
            return String.valueOf(month);
        }
        return Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }
}
