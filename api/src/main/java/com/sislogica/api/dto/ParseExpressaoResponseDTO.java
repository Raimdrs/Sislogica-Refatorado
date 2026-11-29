package com.sislogica.api.dto;

import com.sislogica.api.domain.model.ResultadoParseExpressao;

import java.util.List;

public record ParseExpressaoResponseDTO(
        String expressao,
        boolean valida,
        List<String> variaveis,
        String astJson
) {
    public static ParseExpressaoResponseDTO fromDomain(ResultadoParseExpressao domain) {
        if (domain == null) {
            return null;
        }
        return new ParseExpressaoResponseDTO(
                domain.expressao(),
                domain.valida(),
                domain.variaveis(),
                domain.astJson()
        );
    }
}
