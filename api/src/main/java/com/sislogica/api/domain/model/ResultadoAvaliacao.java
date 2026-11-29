package com.sislogica.api.domain.model;

import java.util.List;

/**
 * Resultado da avaliação automática de uma submissão de exercício na camada de domínio.
 */
public record ResultadoAvaliacao(
        boolean correto,
        int pontuacaoObtida,
        String respostaNormalizada,
        String explicacaoFeedback,
        List<String> passosResolucao
) {
    public ResultadoAvaliacao {
        passosResolucao = passosResolucao == null ? List.of() : List.copyOf(passosResolucao);
    }
}
