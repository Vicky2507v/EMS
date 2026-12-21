package org.example.ems.Security;

import org.springframework.stereotype.Component;
import java.util.regex.Pattern;

@Component
public class PasswordPolicy {
    private static final Pattern STRONG = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,128}$");
    public void validate(String password) {
        if (password == null || !STRONG.matcher(password).matches() || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Password must be 8 or more characters, no more than 72 UTF-8 bytes, and include uppercase, lowercase, a number, and a special character.");
    }
}
