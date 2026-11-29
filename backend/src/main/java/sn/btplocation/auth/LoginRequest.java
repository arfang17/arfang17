package sn.btplocation.auth;

import jakarta.validation.constraints.NotBlank;

/** {@code identifier} : numéro de téléphone ou adresse e-mail. */
public record LoginRequest(@NotBlank String identifier, @NotBlank String password) {
}
