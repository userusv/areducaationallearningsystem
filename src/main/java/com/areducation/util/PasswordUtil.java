package com.areducation.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private static final int WORK_FACTOR = 12;

    private PasswordUtil() {
    }

    public static String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(WORK_FACTOR));
    }

    public static boolean isBCryptHash(String storedPassword) {
        return storedPassword != null
                && (storedPassword.startsWith("$2a$")
                    || storedPassword.startsWith("$2b$")
                    || storedPassword.startsWith("$2y$"));
    }

    public static boolean verify(String submittedPassword, String storedPassword) {
        if (submittedPassword == null || storedPassword == null) {
            return false;
        }

        if (!isBCryptHash(storedPassword)) {
            // Backward compatibility for accounts not yet migrated.
            return storedPassword.equals(submittedPassword);
        }

        try {
            return BCrypt.checkpw(submittedPassword, storedPassword);
        } catch (IllegalArgumentException e) {
            // Treat malformed stored hashes as invalid credentials.
            return false;
        }
    }
}
