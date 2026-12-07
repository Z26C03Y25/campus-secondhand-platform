package com.example.campussecondhand.util;

import java.util.regex.Pattern;

public final class ProductImages {
    private static final Pattern SEPARATOR =
            Pattern.compile("(?<!;base64),\\s*(?=data:image/|https?://|/|\\.\\.?/)", Pattern.CASE_INSENSITIVE);

    private ProductImages() {}

    public static String cover(String images) {
        return images == null || images.isBlank() ? "" : SEPARATOR.split(images.trim(), 2)[0].trim();
    }
}
