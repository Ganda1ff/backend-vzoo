package ru.ulstu.is.server.api.user;

import org.springframework.security.access.prepost.PreAuthorize;
import java.security.Principal;

import jakarta.validation.*;
import jakarta.validation.constraints.NotBlank;

import org.springframework.web.bind.annotation.*;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.service.*;
import ru.ulstu.is.server.api.PageRs;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping(Constants.API_URL + UserController.URL)
public class UserController {
    public static final String URL = "/user";

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public PageRs<UserRs> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        final var currentPage = Math.max(page, 1) - 1;
        final var currentSize = Math.max(size, 1);
        return userService.getAll(currentPage, currentSize);
    }

    @PreAuthorize("hasRole('ADMIN') or #login == authentication.name")
    @GetMapping("/{login}")
    public UserRs get(@PathVariable @NotBlank String login) {
        return userService.getUser(login);
    }

    @PostMapping
    public UserRs create(@RequestBody @Valid UserRq dto) {
        return userService.create(dto);
    }

    @PreAuthorize("#login == authentication.name")
    @PutMapping("/{login}")
    public UserRs update(@RequestBody @Valid UserUpdatePasswordRq dto, @PathVariable @NotBlank String login) {
        return userService.updatePassword(login, dto);
    }

    @PatchMapping("/{login}/block")
    public UserRs block(@PathVariable String login, Principal admin) {
        return userService.setBlocked(login, true, admin.getName());
    }

    @PatchMapping("/{login}/unblock")
    public UserRs unblock(@PathVariable String login, Principal admin) {
        return userService.setBlocked(login, false, admin.getName());
    }

    @DeleteMapping("/{login}")
    public UserRs delete(@PathVariable @NotBlank String login) {
        return userService.delete(login);
    }
}
