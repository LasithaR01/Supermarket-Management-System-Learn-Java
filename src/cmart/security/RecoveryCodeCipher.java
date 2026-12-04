package cmart.security;

import cmart.config.AppInfo;
import java.nio.charset.Charset;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Locale;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * AES helper so a signed-in user can view their own recovery code.
 * Forgot-password still verifies via {@link PasswordHasher}, not this ciphertext.
 * Uses AES/CBC for Java 7 compatibility.
 */
public final class RecoveryCodeCipher {

    private static final String TRANSFORM = "AES/CBC/PKCS5Padding";
    private static final int IV_BYTES = 16;
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private RecoveryCodeCipher() {
    }

    public static String encrypt(char[] plain) {
        if (plain == null || plain.length == 0) {
            throw new IllegalArgumentException("Recovery code is required.");
        }
        byte[] iv = new byte[IV_BYTES];
        new SecureRandom().nextBytes(iv);
        byte[] input = new String(plain).getBytes(UTF8);
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey(), new IvParameterSpec(iv));
            byte[] cipherText = cipher.doFinal(input);
            byte[] packed = new byte[iv.length + cipherText.length];
            System.arraycopy(iv, 0, packed, 0, iv.length);
            System.arraycopy(cipherText, 0, packed, iv.length, cipherText.length);
            return toHex(packed);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not protect recovery code", e);
        } finally {
            for (int i = 0; i < input.length; i++) {
                input[i] = 0;
            }
        }
    }

    public static String decrypt(String packedHex) {
        if (packedHex == null || packedHex.trim().isEmpty()) {
            return null;
        }
        byte[] packed = fromHex(packedHex.trim());
        if (packed.length <= IV_BYTES) {
            throw new IllegalStateException("Recovery code data is corrupt.");
        }
        byte[] iv = new byte[IV_BYTES];
        byte[] cipherText = new byte[packed.length - IV_BYTES];
        System.arraycopy(packed, 0, iv, 0, IV_BYTES);
        System.arraycopy(packed, IV_BYTES, cipherText, 0, cipherText.length);
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), new IvParameterSpec(iv));
            byte[] plain = cipher.doFinal(cipherText);
            return new String(plain, UTF8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not read recovery code", e);
        }
    }

    private static SecretKey secretKey() {
        byte[] seed = (AppInfo.APP_NAME + "|" + AppInfo.SCHEMA_LABEL + "|recovery-v1").getBytes(UTF8);
        byte[] key = new byte[16];
        for (int i = 0; i < seed.length; i++) {
            key[i % key.length] ^= seed[i];
        }
        return new SecretKeySpec(key, "AES");
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format(Locale.ROOT, "%02x", bytes[i]));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        int len = hex.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Invalid hex length");
        }
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            out[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return out;
    }
}
