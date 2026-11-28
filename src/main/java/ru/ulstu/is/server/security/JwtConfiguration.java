package ru.ulstu.is.server.security;

import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import java.util.List;
import java.util.Optional;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import ru.ulstu.is.server.entity.UserEntity;
import ru.ulstu.is.server.repository.UserRepository;


import org.springframework.security.oauth2.jwt.JwtValidators;

@Configuration
public class JwtConfiguration {

    private final JwtProperties properties;

    public JwtConfiguration(JwtProperties properties) {
        this.properties = properties;
    }

    @Bean
    KeyPair jwtSigningKey() throws NoSuchAlgorithmException {
        final KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    @Bean
    JwtEncoder jwtEncoder(KeyPair keyP) {
        return NimbusJwtEncoder
                .withKeyPair((RSAPublicKey) keyP.getPublic(), (RSAPrivateKey) keyP.getPrivate()).build();
    }

    @Bean
    JwtDecoder jwtDecoder(KeyPair keyP) {
        final NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) keyP.getPublic())
                .build();

        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(properties.getIssuer()));

        return decoder;
    }

    @Bean
    Converter<Jwt, AbstractAuthenticationToken> converter(UserRepository userRepository) {
        return jwt -> {
            final String login = jwt.getSubject();
            final Optional<UserEntity> user = login == null
                    ? Optional.empty()
                    : userRepository.findByLoginIgnoreCase(login);

            if (user.isEmpty() || user.get().isBlocked()) {
                throw new OAuth2AuthenticationException(
                        new OAuth2Error("invalid_token", "User not found or blocked", null));
            }

            // Authorities are read from the database, not from a potentially stale JWT claim.
            final UserEntity entity = user.get();
            final var authority = new SimpleGrantedAuthority(entity.getRole().getAuthority());
            return new JwtAuthenticationToken(jwt, List.of(authority), entity.getLogin());
        };
    }

}
