package sn.btplocation.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import sn.btplocation.user.AccountType;

public record RegisterRequest(
        @NotNull AccountType accountType,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 200) String companyName,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Numéro de téléphone invalide") String phone,
        @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 100, message = "Le mot de passe doit contenir entre 8 et 100 caractères") String password,
        boolean acceptTerms) {

    @AssertTrue(message = "Les conditions d'utilisation doivent être acceptées")
    public boolean isTermsAccepted() {
        return acceptTerms;
    }

    @AssertTrue(message = "Nom et prénom requis pour un particulier, raison sociale pour une entreprise")
    public boolean isIdentityValid() {
        if (accountType == null) {
            return true;
        }
        return switch (accountType) {
            case INDIVIDUAL -> notBlank(firstName) && notBlank(lastName);
            case COMPANY -> notBlank(companyName);
        };
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}
