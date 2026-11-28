package com.sislogica.api.domain.logic;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.ResultadoAvaliacao;
import com.sislogica.api.domain.model.TipoExercicio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Estratégia de correção para exercícios de preenchimento de tabela-verdade.
 * Gera a tabela-verdade canônica da fórmula gabarito (variáveis em ordem alfabética,
 * valorações de V..V até F..F) e compara linha a linha com a resposta do aluno.
 */
public class AvaliadorTabelaVerdade implements EstrategiaAvaliacaoExercicio {

    private final ParserProposicional parser;

    public AvaliadorTabelaVerdade() {
        this(new ParserProposicional());
    }

    public AvaliadorTabelaVerdade(ParserProposicional parser) {
        this.parser = parser;
    }

    @Override
    public TipoExercicio tipoSuportado() {
        return TipoExercicio.TABELA_VERDADE;
    }

    @Override
    public ResultadoAvaliacao avaliar(Exercicio exercicio, String respostaTexto, List<Boolean> respostaTabelaVerdade) {
        List<Boolean> valoresAluno = extrairValoresBooleanos(respostaTexto, respostaTabelaVerdade);

        FormulaProposicional formula = parser.parse(exercicio.getGabarito());
        Set<String> conjuntoVariaveis = new TreeSet<>();
        formula.coletarVariaveis(conjuntoVariaveis);

        if (conjuntoVariaveis.size() > ValidadorEquivalenciaDomainService.MAX_VARIAVEIS) {
            throw new IllegalArgumentException(
                    "A fórmula do gabarito excede o limite de "
                            + ValidadorEquivalenciaDomainService.MAX_VARIAVEIS
                            + " variáveis proposicionais."
            );
        }

        List<String> variaveis = List.copyOf(conjuntoVariaveis);
        int n = variaveis.size();
        int totalLinhas = 1 << n;

        if (valoresAluno.size() != totalLinhas) {
            throw new IllegalArgumentException(
                    "A tabela-verdade da fórmula '" + exercicio.getGabarito() + "' possui " + totalLinhas
                            + " linhas (para as variáveis " + variaveis + "), mas foram informados "
                            + valoresAluno.size() + " valores."
            );
        }

        List<String> divergencias = new ArrayList<>();
        List<Boolean> esperado = new ArrayList<>(totalLinhas);

        for (int linha = 0; linha < totalLinhas; linha++) {
            Map<String, Boolean> valoracao = new LinkedHashMap<>();
            for (int bit = 0; bit < n; bit++) {
                boolean valor = ((linha >> (n - 1 - bit)) & 1) == 0;
                valoracao.put(variaveis.get(bit), valor);
            }

            boolean resultadoEsperado = formula.avaliar(valoracao);
            boolean resultadoAluno = valoresAluno.get(linha);
            esperado.add(resultadoEsperado);

            if (resultadoEsperado != resultadoAluno) {
                divergencias.add(
                        "Linha " + (linha + 1) + " " + valoracao
                                + ": esperado " + formatarBooleano(resultadoEsperado)
                                + ", informado " + formatarBooleano(resultadoAluno)
                );
            }
        }

        boolean correto = divergencias.isEmpty();
        int pontuacao = correto ? exercicio.getPontuacaoMaxima() : 0;
        String respostaNormalizada = valoresAluno.stream()
                .map(this::formatarBooleano)
                .reduce((a, b) -> a + "," + b)
                .orElse("");
        String gabaritoFormatado = esperado.stream()
                .map(this::formatarBooleano)
                .reduce((a, b) -> a + "," + b)
                .orElse("");

        List<String> passos = new ArrayList<>();
        passos.add("1. Variáveis identificadas em ordem alfabética: " + variaveis + " (" + totalLinhas + " linhas).");
        passos.add("2. Coluna final esperada para '" + exercicio.getGabarito() + "': [" + gabaritoFormatado + "].");

        String feedback;
        if (correto) {
            passos.add("3. Todas as " + totalLinhas + " valorações coincidem exatamente com o gabarito formal.");
            passos.add("4. Fundamentação: " + exercicio.getExplicacao());
            feedback = "Tabela-verdade correta! Todas as " + totalLinhas + " linhas foram preenchidas corretamente. "
                    + exercicio.getExplicacao();
        } else {
            passos.add("3. Divergências encontradas (" + divergencias.size() + " de " + totalLinhas + " linhas): "
                    + String.join("; ", divergencias) + ".");
            passos.add("4. Fundamentação: " + exercicio.getExplicacao());
            feedback = "Tabela-verdade incorreta. Foram encontradas " + divergencias.size()
                    + " divergência(s): " + divergencias.get(0) + ". " + exercicio.getExplicacao();
        }

        return new ResultadoAvaliacao(correto, pontuacao, respostaNormalizada, feedback, passos);
    }

    private List<Boolean> extrairValoresBooleanos(String respostaTexto, List<Boolean> respostaTabelaVerdade) {
        if (respostaTabelaVerdade != null && !respostaTabelaVerdade.isEmpty()) {
            if (respostaTabelaVerdade.stream().anyMatch(v -> v == null)) {
                throw new IllegalArgumentException("A lista 'tabelaVerdade' não pode conter valores nulos.");
            }
            return List.copyOf(respostaTabelaVerdade);
        }

        if (respostaTexto == null || respostaTexto.isBlank()) {
            throw new IllegalArgumentException(
                    "Para exercícios de tabela-verdade, informe os valores booleanos em 'tabelaVerdade' ou no campo 'resposta' (ex.: 'V,F,V,V')."
            );
        }

        String[] tokens = respostaTexto.trim().split("[,;\\s]+");
        List<Boolean> valores = new ArrayList<>(tokens.length);
        for (String token : tokens) {
            if (token.isBlank()) {
                continue;
            }
            valores.add(parseTokenBooleano(token));
        }

        if (valores.isEmpty()) {
            throw new IllegalArgumentException("Nenhum valor booleano válido foi encontrado na resposta.");
        }

        return valores;
    }

    private boolean parseTokenBooleano(String token) {
        return switch (token.trim().toUpperCase()) {
            case "TRUE", "V", "T", "1" -> true;
            case "FALSE", "F", "0" -> false;
            default -> throw new IllegalArgumentException(
                    "Valor booleano inválido na tabela-verdade: '" + token
                            + "'. Use true/false, V/F, T/F ou 1/0."
            );
        };
    }

    private String formatarBooleano(boolean valor) {
        return valor ? "V" : "F";
    }
}
