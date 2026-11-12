package ru.ulstu.is.server.repository;

import java.util.Optional;
import ru.ulstu.is.server.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends
        JpaRepository<UserEntity, String>

{
    Optional<UserEntity> findByLoginIgnoreCase(String login);
}
