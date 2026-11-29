package sn.btplocation.shared.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(String secret, Duration expiration) {

    public JwtProperties {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("app.security.jwt.secret doit contenir au moins 32 caractères");
        }
        if (expiration == null) {
            expiration = Duration.ofHours(24);
        }
    }
}
