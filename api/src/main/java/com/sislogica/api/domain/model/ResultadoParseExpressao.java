package com.sislogica.api.domain.model;

import java.util.List;

/**
 * Resultado de domínio da análise sintática formal (parsing e geração de AST) de uma fórmula proposicional.
 * Classe 100% pura de domínio, sem dependências de frameworks ou gRPC.
 */
public record ResultadoParseExpressao(
        String expressao,
        boolean valida,
        List<String> variaveis,
        String astJson
) {
    public ResultadoParseExpressao {
        if (expressao == null || expressao.isBlank()) {
            throw new IllegalArgumentException("A expressão proposicional é obrigatória.");
        }
        variaveis = variaveis != null ? List.copyOf(variaveis) : List.of();
        astJson = astJson != null ? astJson : "";
    }
}
