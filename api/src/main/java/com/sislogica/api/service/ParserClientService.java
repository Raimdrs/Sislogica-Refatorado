package com.sislogica.api.service;

import com.sislogica.api.domain.logic.LogicParserPort;
import com.sislogica.api.domain.logic.ValidadorEquivalenciaDomainService;
import com.sislogica.api.domain.model.ResultadoEquivalencia;
import com.sislogica.api.domain.model.ResultadoParseExpressao;
import com.sislogica.api.dto.EquivalenciaRequestDTO;
import com.sislogica.api.dto.EquivalenciaResponseDTO;
import com.sislogica.api.dto.ParseExpressaoRequestDTO;
import com.sislogica.api.dto.ParseExpressaoResponseDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Serviço de aplicação responsável por coordenar chamadas de análise sintática (AST)
 * e validação de equivalências lógicas através da porta de saída {@link LogicParserPort}.
 */
@ApplicationScoped
public class ParserClientService {

    private final LogicParserPort parserPort;

    public ParserClientService() {
        this(new ValidadorEquivalenciaDomainService());
    }

    @Inject
    public ParserClientService(LogicParserPort parserPort) {
        this.parserPort = parserPort != null ? parserPort : new ValidadorEquivalenciaDomainService();
    }

    public ParseExpressaoResponseDTO analisarExpressao(ParseExpressaoRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Os dados da expressão proposicional são obrigatórios.");
        }
        ResultadoParseExpressao resultado = parserPort.analisarExpressao(dto.expressao());
        return ParseExpressaoResponseDTO.fromDomain(resultado);
    }

    public EquivalenciaResponseDTO validarEquivalencia(EquivalenciaRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Os dados da requisição de equivalência são obrigatórios.");
        }
        ResultadoEquivalencia resultado = parserPort.validarEquivalencia(dto.formulaA(), dto.formulaB());
        return EquivalenciaResponseDTO.fromDomain(resultado);
    }
}
