package com.sms.util;

import com.sms.model.Student;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Simple, readable server-side input validation and trimming helper.
 * Each validate* method returns an error message string, or null when valid.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern MOBILE = Pattern.compile("^[0-9]{10}$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final int BCRYPT_MAX_BYTES = 72;

    private ValidationUtil() {}

    public static String trim(String val) {
        return val == null ? "" : val.trim();
    }

    public static boolean isWithinPasswordByteLimit(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES;
    }

    public static String validateStudent(Student s, boolean requireUsername, boolean requirePassword) {
        if (isBlank(s.getFullName()) || s.getFullName().length() < 2 || s.getFullName().length() > 100) {
            return "Full name must be between 2 and 100 characters.";
        }
        if (s.getAge() < 10 || s.getAge() > 100) {
            return "Age must be between 10 and 100.";
        }
        if (!"Male".equals(s.getGender()) && !"Female".equals(s.getGender()) && !"Other".equals(s.getGender())) {
            return "Please select a valid gender (Male, Female, or Other).";
        }
        if (isBlank(s.getEmail()) || s.getEmail().length() > 120 || !EMAIL.matcher(s.getEmail()).matches()) {
            return "Please enter a valid email address (max 120 characters).";
        }
        String profileErr = validateProfileUpdate(s.getMobileNumber(), s.getAddress());
        if (profileErr != null) {
            return profileErr;
        }
        if (isBlank(s.getCourse()) || s.getCourse().length() > 100) {
            return "Course is required (max 100 characters).";
        }
        if (requireUsername && (isBlank(s.getUsername()) || !USERNAME.matcher(s.getUsername()).matches())) {
            return "Username must be 4-20 characters (letters, numbers, underscore only).";
        }
        if (requirePassword) {
            if (isBlank(s.getPassword()) || s.getPassword().length() < 6) {
                return "Password must be at least 6 characters.";
            }
            if (!isWithinPasswordByteLimit(s.getPassword())) {
                return "Password must be 72 characters or fewer.";
            }
        }
        return null;
    }

    public static String validateProfileUpdate(String mobile, String address) {
        if (isBlank(mobile) || !MOBILE.matcher(mobile).matches()) {
            return "Mobile number must be exactly 10 digits.";
        }
        if (isBlank(address) || address.length() < 5 || address.length() > 255) {
            return "Address must be between 5 and 255 characters.";
        }
        return null;
    }

    public static boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }
}
