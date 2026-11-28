package cr.ac.ufidelitas.sc303.sem6.clases;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public final class ClsEncriptar {

    private static final SecureRandom RANDOM = new SecureRandom();

    private ClsEncriptar() {
    }

    public static String generarSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return aHex(bytes);
    }

    public static String encriptaSHA256(String clave, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hash = md.digest(
                    (salt + clave).getBytes(StandardCharsets.UTF_8)
            );

            return aHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 no disponible", e
            );
        }
    }

    public static boolean verificar(
            String clavePlana,
            String salt,
            String hashGuardado) {

        return encriptaSHA256(clavePlana, salt).equals(hashGuardado);
    }

    private static String aHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();

        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }
}