package com.example.campussecondhand.util;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ContentRules {
    private static final Pattern SEPARATORS = Pattern.compile("[\\p{P}\\p{Z}\\s\\p{Cf}]+");
    private static final List<String> RISK_TERMS =
            List.of("代考", "替考", "买卖账号", "出售实名账号", "代开发票", "刷单返利", "刷流水");

    private ContentRules() {}

    public static List<String> match(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        String compact = SEPARATORS.matcher(normalized).replaceAll("");
        return RISK_TERMS.stream().filter(compact::contains).toList();
    }
}
