package com.klu.hastane.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class SifreUtil {

    private SifreUtil() {
    }

    public static String sha256Hex(String hamSifre) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(hamSifre.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algoritması bulunamadı.", e);
        }
    }

    public static boolean dogrula(String hamSifre, String kayitliHash) {
        if (hamSifre == null || kayitliHash == null) {
            return false;
        }
        return MessageDigest.isEqual(
                sha256Hex(hamSifre).getBytes(StandardCharsets.UTF_8),
                kayitliHash.trim().toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }
}
