package com.edumanage.util;

import java.util.List;

/**
 * RFC-4180 CSV formatting helper with spreadsheet formula-injection neutralization.
 */
public final class CsvExportUtil {

    private CsvExportUtil() {
    }

    /**
     * Formats a single CSV cell safely.
     */
    public static String escape(Object raw) {
        if (raw == null) {
            return "";
        }
        String value = String.valueOf(raw);
        if (!value.isEmpty()) {
            char first = value.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@') {
                value = "'" + value;
            }
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (needsQuotes) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Joins row values into a single CSV line terminated by CRLF.
     */
    public static String toCsvRow(List<?> columns) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(columns.get(i)));
        }
        sb.append("\r\n");
        return sb.toString();
    }
}
