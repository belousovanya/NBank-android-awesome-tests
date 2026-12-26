package api.models;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public record User(String username, String password) {
    public static User fromBasicToken(String token) {
        String credentials = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
        String[] parts = credentials.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Expected username:password in admin.token");
        }
        return new User(parts[0], parts[1]);
    }
}
