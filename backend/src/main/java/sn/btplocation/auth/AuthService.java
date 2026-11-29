package sn.btplocation.auth;

import java.time.Instant;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.btplocation.shared.security.JwtService;
import sn.btplocation.shared.web.ConflictException;
import sn.btplocation.user.AccountType;
import sn.btplocation.user.User;
import sn.btplocation.user.UserRepository;
import sn.btplocation.user.UserResponse;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String phone = req.phone().trim();
        String email = blankToNull(req.email());
        if (users.existsByPhone(phone)) {
            throw new ConflictException("Ce numéro de téléphone est déjà utilisé");
        }
        if (email != null && users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Cette adresse e-mail est déjà utilisée");
        }
        boolean individual = req.accountType() == AccountType.INDIVIDUAL;
        User user = new User(
                req.accountType(),
                individual ? req.firstName().trim() : null,
                individual ? req.lastName().trim() : null,
                individual ? null : req.companyName().trim(),
                phone,
                email,
                passwordEncoder.encode(req.password()),
                Instant.now());
        return tokenFor(users.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String identifier = req.identifier().trim();
        User user = (identifier.contains("@")
                ? users.findByEmailIgnoreCase(identifier)
                : users.findByPhone(identifier))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .filter(User::isActive)
                .orElseThrow(() -> new BadCredentialsException("invalid"));
        return tokenFor(user);
    }

    private AuthResponse tokenFor(User user) {
        String token = jwtService.issueToken(user.getId(), user.getRole().name());
        return new AuthResponse(token, "Bearer", jwtService.expiresInSeconds(), UserResponse.from(user));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
