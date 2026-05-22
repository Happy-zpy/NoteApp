package com.noteapp.util;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class NoteEncryption {

    private static final String KEY_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
    private static final int KEY_LENGTH = 256;
    private static final int ITERATIONS = 10000;
    private static final int SALT_LENGTH = 16;
    private static final int IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    public static class EncryptedData {
        public final String ciphertext;
        public final String salt;
        public final String iv;

        EncryptedData(String ciphertext, String salt, String iv) {
            this.ciphertext = ciphertext;
            this.salt = salt;
            this.iv = iv;
        }
    }

    public static EncryptedData encrypt(String plaintext, String password) throws Exception {
        SecureRandom random = new SecureRandom();

        // Generate salt
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);

        // Generate IV
        byte[] iv = new byte[IV_LENGTH];
        random.nextBytes(iv);

        // Derive key
        SecretKey key = deriveKey(password, salt);

        // Encrypt
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        return new EncryptedData(
                Base64.encodeToString(ciphertext, Base64.NO_WRAP),
                Base64.encodeToString(salt, Base64.NO_WRAP),
                Base64.encodeToString(iv, Base64.NO_WRAP)
        );
    }

    public static String decrypt(String ciphertextBase64, String password,
                                  String saltBase64, String ivBase64) throws Exception {
        byte[] ciphertext = Base64.decode(ciphertextBase64, Base64.NO_WRAP);
        byte[] salt = Base64.decode(saltBase64, Base64.NO_WRAP);
        byte[] iv = Base64.decode(ivBase64, Base64.NO_WRAP);

        SecretKey key = deriveKey(password, salt);

        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        byte[] plaintext = cipher.doFinal(ciphertext);

        return new String(plaintext, StandardCharsets.UTF_8);
    }

    private static SecretKey deriveKey(String password, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_ALGORITHM);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKey tmp = factory.generateSecret(spec);
        return new SecretKeySpec(tmp.getEncoded(), "AES");
    }
}
