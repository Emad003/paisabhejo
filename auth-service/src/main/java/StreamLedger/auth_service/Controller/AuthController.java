package StreamLedger.auth_service.Controller;

import StreamLedger.auth_service.dto.LoginRequest;
import StreamLedger.auth_service.dto.PasswordRequest;
import StreamLedger.auth_service.dto.RegisterRequest;
import StreamLedger.auth_service.dto.TokenResponse;
import StreamLedger.auth_service.service.AuthService;
import StreamLedger.auth_service.service.CaptchaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

    @RestController
    @RequestMapping("/api/auth")
    public class AuthController {

        private final AuthService authService;
        private final CaptchaService captchas;

        public AuthController(AuthService authService, CaptchaService captchas) {
            this.authService = authService;
            this.captchas = captchas;
        }

        @PostMapping("/register")
        @ResponseStatus(HttpStatus.CREATED)
        public void register(@Valid @RequestBody RegisterRequest request) {
            captchas.verify(request.captchaId(), request.captcha());
            authService.register(request);
        }

        @PostMapping("/login")
        public TokenResponse login(@Valid @RequestBody LoginRequest request) {
            captchas.verify(request.captchaId(), request.captcha());
            return authService.login(request);
        }

        @GetMapping("/me")
        public String me(@AuthenticationPrincipal Jwt jwt) {
            return "User id: " + jwt.getSubject();
        }

        @PutMapping("/password")
        public void changePassword(@AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody PasswordRequest request) {
            authService.changePassword(Long.valueOf(jwt.getSubject()), request);
        }
        @GetMapping("/captcha")
        public CaptchaService.Captcha captcha() {
            return captchas.create();
        }
    }