package org.mrghtchannel.secura2fa.Utils;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.logging.Logger;

public final class SecretEncryptor {

    private static final String ALGORITHM   = "AES/GCM/NoPadding";
    private static final int    GCM_TAG_LEN = 128; 
    private static final int    IV_LEN      = 12; 
    private static final String KEYSTORE    = "plugins/2FA/data/.keystore";

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    public SecretEncryptor(Logger logger) {
        this.key = loadOrCreateKey(logger);
    }
    public String encrypt(String plaintext) {
        try {
            byte[] iv = new byte[IV_LEN];
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LEN, iv));
            byte[] cipherBytes = cipher.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(iv)
                    + ":" + Base64.getEncoder().encodeToString(cipherBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt TOTP secret", e);
        }
    }

    public String decrypt(String stored) {
        if (stored == null) return null;
        if (!isEncrypted(stored)) return stored;
        try {
            String[] parts = stored.split(":", 2);
            byte[] iv          = Base64.getDecoder().decode(parts[0]);
            byte[] cipherBytes = Base64.getDecoder().decode(parts[1]);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LEN, iv));
            byte[] plain = cipher.doFinal(cipherBytes);
            return new String(plain, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt TOTP secret", e);
        }
    }

    public boolean isEncrypted(String stored) {
        if (stored == null) return false;
        String[] parts = stored.split(":", 2);
        if (parts.length != 2) return false;
        try {
            return Base64.getDecoder().decode(parts[0]).length == IV_LEN
                    && Base64.getDecoder().decode(parts[1]).length > GCM_TAG_LEN / Byte.SIZE;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private SecretKey loadOrCreateKey(Logger logger) {
        File keystoreFile = new File(KEYSTORE);
        if (keystoreFile.exists()) {
            try {
                byte[] keyBytes = Base64.getDecoder().decode(
                        Files.readString(keystoreFile.toPath()).trim());
                return new SecretKeySpec(keyBytes, "AES");
            } catch (Exception e) {
                throw new RuntimeException("Failed to load encryption key from " + KEYSTORE, e);
            }
        }

        try {
            keystoreFile.getParentFile().mkdirs();
            KeyGenerator kg = KeyGenerator.getInstance("AES");
            kg.init(256, random);
            SecretKey newKey = kg.generateKey();
            Files.writeString(keystoreFile.toPath(),
                    Base64.getEncoder().encodeToString(newKey.getEncoded()));
            logger.info("Generated new AES-256 encryption key at " + KEYSTORE);
            return newKey;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate encryption key", e);
        }
    }
}
