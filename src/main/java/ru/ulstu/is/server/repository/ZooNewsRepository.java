package ru.ulstu.is.server.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ulstu.is.server.entity.ZooNewsEntity;
public interface ZooNewsRepository extends JpaRepository<ZooNewsEntity, String> {}
