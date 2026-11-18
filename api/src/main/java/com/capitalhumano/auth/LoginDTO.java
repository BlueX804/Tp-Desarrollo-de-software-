package com.capitalhumano.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginDTO(@NotBlank String usuario, @NotBlank String contrasenia) {
}
