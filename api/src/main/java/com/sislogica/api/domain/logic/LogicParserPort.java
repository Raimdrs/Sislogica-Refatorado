package com.sislogica.api.domain.logic;

import com.sislogica.api.domain.model.ResultadoEquivalencia;
import com.sislogica.api.domain.model.ResultadoParseExpressao;

/**
 * Porta de saída do domínio para análise léxica/sintática (AST) e validação semântica
 * de equivalências entre fórmulas proposicionais.
 *
 * Mantém o domínio e os serviços de aplicação 100% agnósticos ao protocolo de transporte
 * (seja via microsserviço Go por gRPC ou avaliação local de fallback).
 */
public interface LogicParserPort {

    ResultadoParseExpressao analisarExpressao(String expressao);

    ResultadoEquivalencia validarEquivalencia(String formulaA, String formulaB);
}
