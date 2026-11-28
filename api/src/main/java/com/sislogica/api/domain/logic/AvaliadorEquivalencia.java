package com.sislogica.api.domain.logic;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.ResultadoAvaliacao;
import com.sislogica.api.domain.model.ResultadoEquivalencia;
import com.sislogica.api.domain.model.TipoExercicio;

import java.util.List;

/**
 * Estratégia de correção para exercícios de equivalência lógica.
 * Reaproveita o ValidadorEquivalenciaDomainService para provar equivalência semântica
 * entre o gabarito formal e a fórmula submetida pelo aluno.
 */
public class AvaliadorEquivalencia implements EstrategiaAvaliacaoExercicio {

    private final ValidadorEquivalenciaDomainService validador;

    public AvaliadorEquivalencia() {
        this(new ValidadorEquivalenciaDomainService());
    }

    public AvaliadorEquivalencia(ValidadorEquivalenciaDomainService validador) {
        this.validador = validador;
    }

    @Override
    public TipoExercicio tipoSuportado() {
        return TipoExercicio.EQUIVALENCIA;
    }

    @Override
    public ResultadoAvaliacao avaliar(Exercicio exercicio, String respostaTexto, List<Boolean> respostaTabelaVerdade) {
        if (respostaTexto == null || respostaTexto.isBlank()) {
            throw new IllegalArgumentException(
                    "Para exercícios de equivalência lógica, informe a fórmula proposicional no campo 'resposta'."
            );
        }

        String formulaAluno = respostaTexto.trim();
        ResultadoEquivalencia resultado = validador.validar(exercicio.getGabarito(), formulaAluno);

        boolean correto = resultado.equivalentes();
        int pontuacao = correto ? exercicio.getPontuacaoMaxima() : 0;
        int totalLinhas = resultado.tabelaVerdade().size();

        List<String> passos;
        String feedback;

        if (correto) {
            passos = List.of(
                    "1. Fórmula submetida: '" + formulaAluno + "' comparada ao gabarito '" + exercicio.getGabarito() + "'.",
                    "2. Variáveis unificadas: " + resultado.variaveis() + " (" + totalLinhas + " interpretações avaliadas).",
                    "3. Todas as interpretações produziram o mesmo valor-verdade (equivalência semântica comprovada).",
                    "4. Fundamentação: " + exercicio.getExplicacao()
            );
            feedback = "Fórmula equivalente correta! A expressão '" + formulaAluno
                    + "' é semanticamente equivalente ao gabarito '" + exercicio.getGabarito() + "'. "
                    + exercicio.getExplicacao();
        } else {
            passos = List.of(
                    "1. Fórmula submetida: '" + formulaAluno + "' comparada ao gabarito '" + exercicio.getGabarito() + "'.",
                    "2. Variáveis unificadas: " + resultado.variaveis() + " (" + totalLinhas + " interpretações avaliadas).",
                    "3. Contraexemplo encontrado na valoração " + resultado.contraexemplo()
                            + ", onde os resultados divergem.",
                    "4. Fundamentação: " + exercicio.getExplicacao()
            );
            feedback = "Fórmula incorreta. A expressão '" + formulaAluno
                    + "' não é equivalente ao gabarito '" + exercicio.getGabarito()
                    + "'. Contraexemplo: " + resultado.contraexemplo() + ". "
                    + exercicio.getExplicacao();
        }

        return new ResultadoAvaliacao(correto, pontuacao, formulaAluno, feedback, passos);
    }
}
