package com.sislogica.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Payload de submissão de resposta de um estudante para um exercício")
public record SubmissaoRequestDTO(
        @NotBlank(message = "O identificador do aluno é obrigatório")
        @Size(max = 120, message = "O identificador do aluno deve ter no máximo 120 caracteres")
        @Schema(description = "Identificador do estudante (matrícula, e-mail ou nome)", example = "2026001234")
        String alunoIdentificador,

        @Schema(
                description = "Resposta textual do estudante (alternativa selecionada, fórmula proposicional ou valores separados por vírgula)",
                example = "~P v ~Q"
        )
        String resposta,

        @Schema(
                description = "Lista ordenada de valores booleanos para exercícios do tipo TABELA_VERDADE",
                example = "[true, false, true, true]"
        )
        List<Boolean> tabelaVerdade
) {
}
