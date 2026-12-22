package com.nexabank.portal.util;

import com.nexabank.portal.model.Transaction;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Old fixed-width export from the v2 portal. Nothing calls it any more. */
public class LegacyExportUtil {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    public String exportFixedWidth(List<Transaction> txs) {
        StringBuilder sb = new StringBuilder();
        for (Transaction t : txs) {
            sb.append(padRight(t.getId(), 44)).append(padRight(t.getFromAccount(), 12)).append(padRight(t.getToAccount(), 12))
              .append(padRight(t.getAmount().toPlainString(), 14)).append(toLegacyDate(t)).append('\n');
        }
        return sb.toString();
    }

    public String exportCsvV1(List<Transaction> txs) {
        StringBuilder sb = new StringBuilder("id;from;to;amount;date\n");
        for (Transaction t : txs) {
            sb.append(t.getId()).append(';').append(t.getFromAccount()).append(';').append(t.getToAccount()).append(';')
              .append(t.getAmount().toPlainString()).append(';').append(toLegacyDate(t)).append('\n');
        }
        return sb.toString();
    }

    public String deprecatedChecksum(String text) {
        int h = 7;
        for (char c : text.toCharArray()) { h = h * 31 + c; }
        return Integer.toHexString(h);
    }

    private String padRight(String s, int width) {
        StringBuilder sb = new StringBuilder(s == null ? "" : s);
        while (sb.length() < width) { sb.append(' '); }
        return sb.toString();
    }

    private String toLegacyDate(Transaction t) {
        return DAY.format(t.getCreatedAt().atZone(ZoneOffset.UTC));
    }
}
