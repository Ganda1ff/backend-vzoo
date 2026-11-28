package ru.ulstu.is.server.api.auth;

import java.time.Duration;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import ru.ulstu.is.server.api.user.UserRq;
import ru.ulstu.is.server.api.user.UserRs;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.security.JwtProperties;
import ru.ulstu.is.server.service.AuthService;
import ru.ulstu.is.server.service.UserService;

@RestController
@RequestMapping(AuthController.URL)
public class AuthController {
    public static final String URL = "/auth";
    private final AuthService authService;
    private final UserService users;
    private final JwtProperties properties;
    private final Environment environment;
    @Value("${vzoo.frontend-origin:http://localhost:5173}")
    private String frontendOrigin;

    public AuthController(AuthService authService, UserService users, JwtProperties properties,
            Environment environment) {
        this.authService = authService;
        this.users = users;
        this.properties = properties;
        this.environment = environment;
    }

    private ResponseCookie cookie(String token, Duration age) {
        return ResponseCookie.from("refreshToken", token)
                .httpOnly(true).secure(!environment.matchesProfiles("dev", "test"))
                .sameSite("Strict").path(URL).maxAge(age).build();
    }

    private void checkOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.equals(frontendOrigin)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginRs> login(@Valid @RequestBody LoginRq dto) {
        var tokens = authService.login(dto);
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                cookie(tokens.refreshToken(), properties.getRefreshTtl()).toString())
                .body(LoginRs.fromTokens(tokens));
    }

    @PostMapping("/signup")
    public UserRs signup(@Valid @RequestBody UserRq dto) {
        return users.create(dto);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginRs> refresh(@CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletRequest request) {
        checkOrigin(request);
        if (refreshToken == null)
            return ResponseEntity.status(401).build();
        try {
            var tokens = authService.refresh(refreshToken);
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                    cookie(tokens.refreshToken(), properties.getRefreshTtl()).toString())
                    .body(LoginRs.fromTokens(tokens));
        } catch (ru.ulstu.is.server.error.InvalidValueException e) {
            return ResponseEntity.status(401).header(HttpHeaders.SET_COOKIE,
                    cookie("", Duration.ZERO).toString()).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletRequest request) {
        checkOrigin(request);
        authService.logout(refreshToken);
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                cookie("", Duration.ZERO).toString()).build();
    }

    @GetMapping(Constants.WHOAMI)
    public UserRs whoami(Authentication auth) {
        return users.getUser(auth.getName());
    }
}
