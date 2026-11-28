package ru.ulstu.is.server.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import ru.ulstu.is.server.api.auth.LoginRq;
import ru.ulstu.is.server.error.InvalidValueException;
import ru.ulstu.is.server.security.JwtProperties;
import ru.ulstu.is.server.security.SecurityUtils;
import ru.ulstu.is.server.security.model.StoredToken;
import ru.ulstu.is.server.security.model.Tokens;

@Service
public class AuthService {
    private final Map<String, StoredToken> refreshTokens = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder encoder;
    private final JwtProperties properties;
    private final UserService userService;

    public AuthService(AuthenticationManager authenticationManager, JwtEncoder encoder,
                       JwtProperties properties, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.encoder = encoder;
        this.properties = properties;
        this.userService = userService;
    }

    private String createAccessToken(String username, List<String> roles) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.getIssuer())
                .subject(username)
                .issuedAt(now)
                .expiresAt(now.plus(properties.getAccessTtl()))
                .claim(properties.getUserRoleClaim(), roles)
                .build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private String createRefreshToken(String username, String familyId) {
        byte[] data = new byte[32];
        random.nextBytes(data);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(data);
        refreshTokens.put(SecurityUtils.sha256(token),
                new StoredToken(username, familyId, Instant.now().plus(properties.getRefreshTtl()), null));
        return token;
    }

    public Tokens login(LoginRq dto) {
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(dto.login(), dto.password()));
        String access = createAccessToken(auth.getName(), SecurityUtils.getRoles(auth.getAuthorities()));
        String refresh = createRefreshToken(auth.getName(), UUID.randomUUID().toString());
        return new Tokens(access, refresh, properties.getAccessTtl().toSeconds());
    }

    public synchronized Tokens refresh(String raw) {
        if (raw == null || raw.isBlank()) throw new InvalidValueException("refresh token");
        String hash = SecurityUtils.sha256(raw);
        StoredToken stored = refreshTokens.get(hash);
        if (stored == null || !stored.expiresAt().isAfter(Instant.now()))
            throw new InvalidValueException("refresh token");
        if (stored.usedAt() != null) {
            refreshTokens.values().removeIf(token -> token.familyId().equals(stored.familyId()));
            throw new InvalidValueException("refresh token reused");
        }
        // Mark old token as used; replay of a rotated token revokes the entire family.
        refreshTokens.put(hash, new StoredToken(stored.username(), stored.familyId(), stored.expiresAt(), Instant.now()));
        try {
            var details = userService.loadUserByUsername(stored.username());
            if (!details.isEnabled()) {
                refreshTokens.values().removeIf(token -> token.familyId().equals(stored.familyId()));
                throw new InvalidValueException("blocked user");
            }
            String access = createAccessToken(details.getUsername(), SecurityUtils.getRoles(details.getAuthorities()));
            String next = createRefreshToken(details.getUsername(), stored.familyId());
            return new Tokens(access, next, properties.getAccessTtl().toSeconds());
        } catch (UsernameNotFoundException e) {
            refreshTokens.values().removeIf(token -> token.familyId().equals(stored.familyId()));
            throw new InvalidValueException("refresh token");
        }
    }

    public synchronized void logout(String raw) {
        if (raw != null && !raw.isBlank()) refreshTokens.remove(SecurityUtils.sha256(raw));
    }
}
