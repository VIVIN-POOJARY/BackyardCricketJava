package model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class User {
    private static final int ITERATIONS = 100000;
    private static final int KEY_LENGTH = 256;

    private String username;
    private byte[] salt;
    private byte[] passwordHash;

    public User(String username, String password) throws GeneralSecurityException {
        this.username = username;
        this.salt = new byte[16];
        new SecureRandom().nextBytes(this.salt);
        this.passwordHash = hashPassword(password, this.salt);
    }

    public User(String username, byte[] salt, byte[] passwordHash) {
        this.username = username;
        this.salt = salt.clone();
        this.passwordHash = passwordHash.clone();
    }

    public String getUsername() {
        return username;
    }

    public byte[] getSalt() {
        return salt.clone();
    }

    public byte[] getPasswordHash() {
        return passwordHash.clone();
    }

    public boolean hasPassword(String password) throws GeneralSecurityException {
        return MessageDigest.isEqual(passwordHash, hashPassword(password, salt));
    }

    private byte[] hashPassword(String password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec keySpec = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            return keyFactory.generateSecret(keySpec).getEncoded();
        } finally {
            keySpec.clearPassword();
        }
    }
}
