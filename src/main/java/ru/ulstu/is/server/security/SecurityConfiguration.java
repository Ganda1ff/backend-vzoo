package ru.ulstu.is.server.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import ru.ulstu.is.server.configuration.Constants;

@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {

    private final Environment environment;

    @Value("${vzoo.frontend-origin:http://localhost:5173}")
    private String frontendOrigin;

    public SecurityConfiguration(Environment environment) {
        this.environment = environment;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(
            UserDetailsService users,
            PasswordEncoder encoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);

        return new ProviderManager(provider);
    }

    @Bean
    SecurityFilterChain apiSecurity(
            HttpSecurity http,
            Converter<Jwt, AbstractAuthenticationToken> converter) throws Exception {

        http.csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> {

                    // Предварительные CORS-запросы
                    auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();

                    // Вход, регистрация, обновление токенов и выход
                    auth.requestMatchers(
                            "/auth/login",
                            "/auth/signup",
                            "/auth/refresh",
                            "/auth/logout").permitAll();

                    // Swagger и обработка ошибок
                    auth.requestMatchers(
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/error").permitAll();

                    // Консоль H2 для администратора в dev
                    if (environment.matchesProfiles("dev")) {
                        auth.requestMatchers("/h2-console/**").hasRole("ADMIN");
                    }

                    // Публичное получение данных
                    auth.requestMatchers(
                            HttpMethod.GET,
                            Constants.API_URL + "/animals",
                            Constants.API_URL + "/animals/**",
                            Constants.API_URL + "/habitats",
                            Constants.API_URL + "/habitats/**",
                            Constants.API_URL + "/diets",
                            Constants.API_URL + "/diets/**",
                            Constants.API_URL + "/ticketTypes",
                            Constants.API_URL + "/ticketTypes/**",
                            Constants.API_URL + "/news",
                            Constants.API_URL + "/news/**").permitAll();

                    // Оформление заказов авторизованными пользователями
                    auth.requestMatchers(
                            HttpMethod.POST,
                            Constants.API_URL + "/ticketOrders",
                            Constants.API_URL + "/ticketOrders/**").authenticated();

                    // Создание подписки
                    auth.requestMatchers(
                            HttpMethod.POST,
                            Constants.API_URL + "/subscriptions").permitAll();

                    // Остальные методы REST API требуют авторизации
                    auth.requestMatchers(
                            Constants.API_URL + "/**").authenticated();

                    // Получение текущего пользователя
                    auth.requestMatchers("/auth/whoami").authenticated();

                    // Все остальные запросы запрещены
                    auth.anyRequest().denyAll();
                })
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));

        return http.build();
    }

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(frontendOrigin));
        config.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}