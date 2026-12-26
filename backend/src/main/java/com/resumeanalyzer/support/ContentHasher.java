package com.resumeanalyzer.support;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** SHA-256 over normalised parts, used to recognise an identical scan request. */
public final class ContentHasher {

    private ContentHasher() {}

    /** Parts are trimmed and joined with a NUL separator so ("ab","c") never equals ("a","bc"). */
    public static String sha256Hex(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            sb.append(p == null ? "" : p.trim()).append('\u0000');
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(sb.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
