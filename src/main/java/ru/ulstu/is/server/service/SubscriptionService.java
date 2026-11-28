package ru.ulstu.is.server.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.subscription.SubscriptionRq;
import ru.ulstu.is.server.api.subscription.SubscriptionRs;
import ru.ulstu.is.server.entity.SubscriptionEntity;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.repository.SubscriptionRepository;

@Service
public class SubscriptionService {
    private final SubscriptionRepository repository;

    public SubscriptionService(SubscriptionRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SubscriptionEntity getEntity(String id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Subscription", "id", id));
    }

    @Transactional(readOnly = true)
    public ru.ulstu.is.server.api.PageRs<SubscriptionRs> getPage(int page, int size) {
        var result = repository
                .findAll(org.springframework.data.domain.PageRequest.of(page, size,
                        org.springframework.data.domain.Sort.by("id")))
                .map(SubscriptionRs::fromEntity);
        return ru.ulstu.is.server.api.PageRs.from(result);
    }

    @Transactional
    public List<SubscriptionRs> getAll() {
        return repository.findAll().stream().map(SubscriptionRs::fromEntity).toList();
    }

    @Transactional
    public SubscriptionRs get(String id) {
        return SubscriptionRs.fromEntity(getEntity(id));
    }

    @Transactional
    public SubscriptionRs create(SubscriptionRq dto) {
        return SubscriptionRs.fromEntity(repository.save(dto.toEntity()));
    }

    @Transactional
    public SubscriptionRs update(String id, SubscriptionRq dto) {
        final SubscriptionEntity entity = getEntity(id);
        dto.applyTo(entity);
        return SubscriptionRs.fromEntity(repository.save(entity));
    }

    @Transactional
    public SubscriptionRs delete(String id) {
        final SubscriptionEntity entity = getEntity(id);
        repository.delete(entity);
        return SubscriptionRs.fromEntity(entity);
    }
}
