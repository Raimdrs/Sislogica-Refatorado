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

@ApplicationScoped
public class EquivalenciaService {

    private final LogicParserPort parserPort;

    public EquivalenciaService() {
        this(new ValidadorEquivalenciaDomainService());
    }

    @Inject
    public EquivalenciaService(LogicParserPort parserPort) {
        this.parserPort = parserPort != null ? parserPort : new ValidadorEquivalenciaDomainService();
    }

    public EquivalenciaResponseDTO validar(EquivalenciaRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Os dados da requisição de equivalência são obrigatórios.");
        }
        ResultadoEquivalencia resultado = parserPort.validarEquivalencia(dto.formulaA(), dto.formulaB());
        return EquivalenciaResponseDTO.fromDomain(resultado);
    }

    public ParseExpressaoResponseDTO analisarExpressao(ParseExpressaoRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Os dados da expressão proposicional são obrigatórios.");
        }
        ResultadoParseExpressao resultado = parserPort.analisarExpressao(dto.expressao());
        return ParseExpressaoResponseDTO.fromDomain(resultado);
    }
}
