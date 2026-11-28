package ru.ulstu.is.server.security;

import java.time.Duration;

import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String issuer = "v-zoo";

    private Duration accessTtl = Duration.ofMinutes(15);

    private Duration refreshTtl = Duration.ofDays(14);

    private String userRoleClaim = "roles";
}
