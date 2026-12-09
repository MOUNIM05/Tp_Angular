package com.mounim.tp_angular.products;

import jakarta.validation.constraints.NotNull;

public record UpdateSelectionRequest(
        @NotNull(message = "Le champ selected est obligatoire.") Boolean selected
) {
}
