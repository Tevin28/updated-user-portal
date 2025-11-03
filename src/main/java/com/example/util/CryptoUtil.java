package com.example.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class CryptoUtil {
    private static final String ALG = "AES";
    private static final String TRANS = "AES/GCM/NoPadding";
    private static final int GCM_TAG_BITS = 128;
    private static final int IV_BYTES = 12;

    private static SecretKey loadKey() {
        String b64 = System.getenv("APP_AES_KEY_B64");
        if (b64 == null) {
            throw new IllegalStateException("APP_AES_KEY_B64 not set in environment!");
        }
        byte[] keyBytes = Base64.getDecoder().decode(b64);
        return new SecretKeySpec(keyBytes, ALG);
    }

    public static String encrypt(String plaintext) throws Exception {
        if (plaintext == null) return null;
        SecretKey key = loadKey();
        byte[] iv = new byte[IV_BYTES];
        new SecureRandom().nextBytes(iv);
        Cipher cipher = Cipher.getInstance(TRANS);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] ct = cipher.doFinal(plaintext.getBytes("UTF-8"));

        byte[] output = new byte[IV_BYTES + ct.length];
        System.arraycopy(iv, 0, output, 0, IV_BYTES);
        System.arraycopy(ct, 0, output, IV_BYTES, ct.length);

        return Base64.getEncoder().encodeToString(output);
    }

    public static String decrypt(String base64CipherText) throws Exception {
        if (base64CipherText == null) return null;
        byte[] input = Base64.getDecoder().decode(base64CipherText);
        byte[] iv = new byte[IV_BYTES];
        byte[] ct = new byte[input.length - IV_BYTES];
        System.arraycopy(input, 0, iv, 0, IV_BYTES);
        System.arraycopy(input, IV_BYTES, ct, 0, ct.length);

        SecretKey key = loadKey();
        Cipher cipher = Cipher.getInstance(TRANS);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] pt = cipher.doFinal(ct);

        return new String(pt, "UTF-8");
    }
}
