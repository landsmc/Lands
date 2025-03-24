package net.server.lands.authentication.util;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

import java.nio.charset.StandardCharsets;

public class ArgonUtil {

    private static final Argon2 argon2 = Argon2Factory.create();

    public static String generateHash(String password) {
        byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);

        return argon2.hash(3, 65536, 1, passwordBytes);
    }

    public static boolean checkHash(String hash, String password) {
        return argon2.verify(hash, password.getBytes(StandardCharsets.UTF_8));
    }
}
