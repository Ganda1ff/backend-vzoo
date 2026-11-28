package ru.ulstu.is.server.service;

import ru.ulstu.is.server.repository.UserRepository;
import ru.ulstu.is.server.security.UserPrincipal;

import java.util.Objects;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.user.*;
import ru.ulstu.is.server.entity.*;
import ru.ulstu.is.server.error.*;
import ru.ulstu.is.server.api.PageRs;

@Service
@Transactional
public class UserService implements UserDetailsService {

    private static final String LOGIN_PASSWORD_ERROR = "login or password";

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // разобраться
    public PageRs<UserRs> getAll(int page, int size) {
        final var result = userRepository.findAll(PageRequest.of(page, size,
                Sort.by("id")))
                .map(UserRs::fromEntity);

        return PageRs.from(result);
    }

    public UserRs getUser(String login) {
        final UserEntity entity = userRepository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new NotFoundException("User", "login", login));

        return UserRs.fromEntity(entity);
    }

    public UserRs create(UserRq dto) {
        if (userRepository.findByLoginIgnoreCase(dto.login()).isPresent()) {
            throw new InvalidValueException(LOGIN_PASSWORD_ERROR);
        }

        if (!Objects.equals(dto.password(), dto.confirmPassword())) {
            throw new InvalidValueException(LOGIN_PASSWORD_ERROR);
        }

        final UserEntity entity = new UserEntity();
        entity.setLogin(dto.login());

        entity.setPassword(passwordEncoder.encode(dto.password()));
        entity.setRole(UserRole.USER);

        UserEntity createdEntity = userRepository.save(entity);

        return UserRs.fromEntity(createdEntity);
    }

    public UserRs updatePassword(String login, UserUpdatePasswordRq dto) {
        final UserEntity entity = userRepository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new NotFoundException("User", "login", login));

        if (!passwordEncoder.matches(dto.oldPassword(),
                entity.getPassword())) {
            throw new InvalidValueException(LOGIN_PASSWORD_ERROR);
        }

        if (!Objects.equals(dto.newPassword(), dto.confirmNewPassword())) {
            throw new InvalidValueException(LOGIN_PASSWORD_ERROR);
        }

        entity.setPassword(passwordEncoder.encode(dto.newPassword()));

        UserEntity updatedEntity = userRepository.save(entity);

        return UserRs.fromEntity(updatedEntity);
    }

    public UserRs setBlocked(String login, boolean blocked, String adminLogin) {
        final UserEntity entity = userRepository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new NotFoundException("User", "login", login));

        if (blocked && entity.getLogin().equalsIgnoreCase(adminLogin)) {
            throw new InvalidValueException("Cannot block your own account");
        }

        entity.setBlocked(blocked);
        return UserRs.fromEntity(userRepository.save(entity));
    }

    public UserRs delete(String login) {
        final UserEntity entity = userRepository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new NotFoundException("User", "login", login));

        userRepository.delete(entity);

        return UserRs.fromEntity(entity);
    }

    // реализация UserDetailsService
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        final UserEntity entity = userRepository.findByLoginIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found"));

        return new UserPrincipal(entity);
    }

}
