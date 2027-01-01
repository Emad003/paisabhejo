package StreamLedger.auth_service.service;

import StreamLedger.auth_service.Repository.UserRepository;
import StreamLedger.auth_service.dto.LoginRequest;
import StreamLedger.auth_service.dto.PasswordRequest;
import StreamLedger.auth_service.dto.RegisterRequest;
import StreamLedger.auth_service.dto.TokenResponse;
import StreamLedger.auth_service.entity.User;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtEncoder jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public void register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        users.save(new User(email, encoder.encode(request.password())));
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)  // keeps the failure count
    public TokenResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email().toLowerCase(Locale.ROOT))
                .orElseThrow(this::invalidLogin);

        if (user.isLocked()) {
            throw invalidLogin();
        }
        if (!encoder.matches(request.password(), user.getPasswordHash())) {
            user.loginFailed();
            throw invalidLogin();
        }
        user.loginSucceeded();

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(15)))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return new TokenResponse(
                jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue());
    }

    @Transactional
    public void changePassword(Long userId, PasswordRequest request) {
        User user = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!encoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is wrong");
        }
        user.changePassword(encoder.encode(request.newPassword()));
    }

    private ResponseStatusException invalidLogin() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }
}





