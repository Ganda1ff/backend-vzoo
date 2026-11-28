package ru.ulstu.is.server.configuration;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.ulstu.is.server.entity.UserEntity;
import ru.ulstu.is.server.entity.UserRole;
import ru.ulstu.is.server.repository.UserRepository;

@Configuration
@Profile("dev")
public class DemoUsersInitializer {
    @Bean
    ApplicationRunner demoUsers(UserRepository repository, PasswordEncoder encoder) {
        return args -> {
            createIfMissing(repository, encoder, "admin", "LabAdmin2026!", UserRole.ADMIN);
            createIfMissing(repository, encoder, "user", "LabUser2026!", UserRole.USER);
        };
    }

    private void createIfMissing(UserRepository repository, PasswordEncoder encoder,
                                 String login, String password, UserRole role) {
        if (repository.findByLoginIgnoreCase(login).isPresent()) return;
        UserEntity user = new UserEntity();
        user.setLogin(login);
        user.setPassword(encoder.encode(password));
        user.setRole(role);
        repository.save(user);
    }
}
