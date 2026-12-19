package com.demo.util;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public final class Passwords {
    private static final SecureRandom RNG = new SecureRandom();
    private static final int ITERATIONS=600000;
    private Passwords() {}
    private static byte[] derive(String password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        finally { spec.clearPassword(); }
    }
    public static String hash(String password) {
        try {
            byte[] salt=new byte[16]; RNG.nextBytes(salt);
            return Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(derive(password,salt));
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
    public static boolean verify(String password,String stored) {
        try {
            String[] p=stored.split(":");
            return p.length==2&&MessageDigest.isEqual(derive(password,Base64.getDecoder().decode(p[0])),Base64.getDecoder().decode(p[1]));
        } catch (Exception e) { return false; }
    }
}
