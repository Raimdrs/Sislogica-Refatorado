package com.sislogica.api.dto;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.TipoExercicio;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Representação pública de um exercício de lógica formal (sem expor o gabarito)")
public record ExercicioResponseDTO(
        Long id,
        String titulo,
        String enunciado,
        TipoExercicio tipo,
        List<String> alternativas,
        int pontuacaoMaxima,
        Instant criadoEm
) {
    public static ExercicioResponseDTO fromDomain(Exercicio exercicio) {
        return new ExercicioResponseDTO(
                exercicio.getId(),
                exercicio.getTitulo(),
                exercicio.getEnunciado(),
                exercicio.getTipo(),
                exercicio.getAlternativas(),
                exercicio.getPontuacaoMaxima(),
                exercicio.getCriadoEm()
        );
    }
}
