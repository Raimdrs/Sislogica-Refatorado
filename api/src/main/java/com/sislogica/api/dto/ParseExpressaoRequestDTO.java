package com.sislogica.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ParseExpressaoRequestDTO(
        @NotBlank(message = "A expressão proposicional é obrigatória.")
        @Size(max = 500, message = "A expressão proposicional deve ter no máximo 500 caracteres.")
        String expressao
) {
}
