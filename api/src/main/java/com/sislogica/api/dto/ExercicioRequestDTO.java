package com.sislogica.api.dto;

import com.sislogica.api.domain.model.TipoExercicio;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Dados para cadastro de um exercício prático de lógica formal")
public record ExercicioRequestDTO(
        @NotBlank(message = "O título do exercício é obrigatório")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
        @Schema(description = "Título do exercício", example = "Lei de De Morgan")
        String titulo,

        @NotBlank(message = "O enunciado do exercício é obrigatório")
        @Schema(description = "Enunciado completo apresentado ao estudante", example = "Escreva uma fórmula equivalente a ~(P ^ Q)")
        String enunciado,

        @NotNull(message = "O tipo do exercício é obrigatório")
        @Schema(description = "Tipo do exercício", example = "EQUIVALENCIA")
        TipoExercicio tipo,

        @Schema(description = "Alternativas disponíveis (obrigatório para MULTIPLA_ESCOLHA)")
        List<String> alternativas,

        @NotBlank(message = "O gabarito formal é obrigatório")
        @Schema(description = "Gabarito formal (alternativa correta ou fórmula proposicional)", example = "~(P ^ Q)")
        String gabarito,

        @NotBlank(message = "A explicação da resolução é obrigatória")
        @Schema(description = "Explicação didática da resolução", example = "Pela Lei de De Morgan, a negação da conjunção equivale à disjunção das negações: ~P v ~Q.")
        String explicacao,

        @Min(value = 1, message = "A pontuação máxima deve ser de no mínimo 1")
        @Schema(description = "Pontuação máxima atribuída ao exercício", example = "10")
        Integer pontuacaoMaxima
) {
}
