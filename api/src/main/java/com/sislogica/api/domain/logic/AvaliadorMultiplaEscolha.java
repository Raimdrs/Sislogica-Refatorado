package com.sislogica.api.domain.logic;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.ResultadoAvaliacao;
import com.sislogica.api.domain.model.TipoExercicio;

import java.util.List;

/**
 * Estratégia de correção para exercícios de múltipla escolha.
 */
public class AvaliadorMultiplaEscolha implements EstrategiaAvaliacaoExercicio {

    @Override
    public TipoExercicio tipoSuportado() {
        return TipoExercicio.MULTIPLA_ESCOLHA;
    }

    @Override
    public ResultadoAvaliacao avaliar(Exercicio exercicio, String respostaTexto, List<Boolean> respostaTabelaVerdade) {
        if (respostaTexto == null || respostaTexto.isBlank()) {
            throw new IllegalArgumentException(
                    "Para exercícios de múltipla escolha, informe a alternativa selecionada no campo 'resposta'."
            );
        }

        String respostaNormalizada = respostaTexto.trim();
        String gabarito = exercicio.getGabarito().trim();
        boolean correto = normalizarComparacao(respostaNormalizada).equals(normalizarComparacao(gabarito));
        int pontuacao = correto ? exercicio.getPontuacaoMaxima() : 0;

        List<String> passos = correto
                ? List.of(
                        "1. Alternativa selecionada: '" + respostaNormalizada + "'.",
                        "2. Conferência com o gabarito formal: corresponde exatamente à resposta esperada ('" + gabarito + "').",
                        "3. Fundamentação: " + exercicio.getExplicacao()
                )
                : List.of(
                        "1. Alternativa selecionada: '" + respostaNormalizada + "'.",
                        "2. Conferência com o gabarito formal: a resposta correta é '" + gabarito + "'.",
                        "3. Fundamentação: " + exercicio.getExplicacao()
                );

        String feedback = correto
                ? "Resposta correta! " + exercicio.getExplicacao()
                : "Resposta incorreta. A alternativa correta é '" + gabarito + "'. " + exercicio.getExplicacao();

        return new ResultadoAvaliacao(correto, pontuacao, respostaNormalizada, feedback, passos);
    }

    private String normalizarComparacao(String texto) {
        return texto.trim().replaceAll("\\s+", " ").toUpperCase();
    }
}
