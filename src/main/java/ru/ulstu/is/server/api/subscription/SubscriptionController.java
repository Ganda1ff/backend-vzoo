package ru.ulstu.is.server.api.subscription;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.service.SubscriptionService;

@RestController
@RequestMapping(Constants.API_URL + SubscriptionController.URL)
public class SubscriptionController {
    public static final String URL = "/subscriptions";
    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PreAuthorize("hasRole(\'ADMIN\')")

    @GetMapping
    public List<SubscriptionRs> getAll() {
        return subscriptionService.getAll();
    }

    @PreAuthorize("hasRole(\'ADMIN\')")

    @GetMapping("/page")
    public ru.ulstu.is.server.api.PageRs<SubscriptionRs> page(
            @RequestParam(defaultValue = "0") @jakarta.validation.constraints.Min(0) int page,
            @RequestParam(defaultValue = "12") @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(100) int size) {
        return subscriptionService.getPage(page, size);
    }

    @PreAuthorize("hasRole(\'ADMIN\')")

    @GetMapping("/{id}")
    public SubscriptionRs get(@PathVariable String id) {
        return subscriptionService.get(id);
    }

    @PostMapping
    public SubscriptionRs create(@RequestBody @Valid SubscriptionRq dto) {
        return subscriptionService.create(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public SubscriptionRs update(@PathVariable String id, @RequestBody @Valid SubscriptionRq dto) {
        return subscriptionService.update(id, dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public SubscriptionRs delete(@PathVariable String id) {
        return subscriptionService.delete(id);
    }
}
