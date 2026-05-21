package com.roombooking.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {
    private PasswordUtil() {}

    public static String hash(String plainText)              { return BCrypt.hashpw(plainText, BCrypt.gensalt(12)); }
    public static boolean verify(String plain, String hash)  { return BCrypt.checkpw(plain, hash); }
}