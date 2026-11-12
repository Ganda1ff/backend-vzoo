package ru.ulstu.is.server.api.user;

import jakarta.validation.constraints.*;

public record UserUpdatePasswordRq(
        @NotBlank @Size(min = 5) String oldPassword,
        @NotBlank @Size(min = 5) String newPassword,
        @NotBlank @Size(min = 5) String confirmNewPaasword) {

}
