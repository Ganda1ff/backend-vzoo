package ru.ulstu.is.server.api;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.ulstu.is.server.entity.ZooNewsEntity;
import ru.ulstu.is.server.repository.ZooNewsRepository;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/1.0/news")
public class ZooNewsController {
    private final ZooNewsRepository repository;

    public ZooNewsController(ZooNewsRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ZooNewsEntity> getAll() {
        return repository.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Transactional
    public ZooNewsEntity create(@RequestBody ZooNewsEntity news) {
        news.setId(null);
        return repository.save(news);
    }
}
