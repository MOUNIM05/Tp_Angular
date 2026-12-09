package com.mounim.tp_angular.products;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank(message = "Le nom est obligatoire.")
        @Size(min = 2, max = 120, message = "Le nom doit contenir entre 2 et 120 caractères.")
        String name,
        @NotNull(message = "Le prix est obligatoire.")
        @DecimalMin(value = "0.00", message = "Le prix doit être positif ou nul.")
        @Digits(integer = 10, fraction = 2, message = "Le prix doit avoir au plus 10 chiffres et 2 décimales.")
        BigDecimal price,
        boolean selected
) {
    public CreateProductRequest {
        // Valider le nom normalisé pour refuser aussi les noms composés d'espaces.
        if (name != null) {
            name = name.strip();
        }
    }
}
