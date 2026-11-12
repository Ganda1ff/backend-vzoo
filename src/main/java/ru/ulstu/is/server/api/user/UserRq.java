package ru.ulstu.is.server.api.user;

import jakarta.validation.constraints.*;

public record UserRq(
        @NotBlank @Size(min = 2) String login,
        @NotBlank @Size(min = 5) String password,
        @NotBlank @Size(min = 5) String confirmPassword) {

}
