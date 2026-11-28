package ru.ulstu.is.server.api.auth;

import jakarta.validation.constraints.NotBlank;
public record LoginRq(@NotBlank String login, @NotBlank String password) {}
