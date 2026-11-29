package com.sislogica.api.infrastructure.grpc;

import com.sislogica.api.domain.logic.LogicParserPort;
import com.sislogica.api.domain.logic.ValidadorEquivalenciaDomainService;
import com.sislogica.api.domain.model.LinhaTabelaVerdade;
import com.sislogica.api.domain.model.ResultadoEquivalencia;
import com.sislogica.api.domain.model.ResultadoParseExpressao;
import com.sislogica.api.parser.v1.LogicParserServiceGrpc;
import com.sislogica.api.parser.v1.ParseExpressionRequest;
import com.sislogica.api.parser.v1.ParseExpressionResponse;
import com.sislogica.api.parser.v1.TruthTableRow;
import com.sislogica.api.parser.v1.ValidateEquivalenceRequest;
import com.sislogica.api.parser.v1.ValidateEquivalenceResponse;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.quarkus.grpc.GrpcClient;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Adaptador de infraestrutura que integra a API Quarkus ao microsserviço de parser em Go via gRPC.
 *
 * Cumpre os requisitos de Clean Architecture e resiliência (T6 / Issue 06):
 * - Chamada sempre com prazo explícito (withDeadlineAfter);
 * - Tradução de INVALID_ARGUMENT em IllegalArgumentException (HTTP 400 Problem Details);
 * - Degradação graciosa (fallback local) quando o serviço Go estiver indisponível (UNAVAILABLE)
 *   ou exceder o prazo (DEADLINE_EXCEEDED).
 */
@ApplicationScoped
public class GrpcLogicParserAdapter implements LogicParserPort {

    private static final Logger LOG = Logger.getLogger(GrpcLogicParserAdapter.class);

    @GrpcClient("parser")
    LogicParserServiceGrpc.LogicParserServiceBlockingStub parserStub;

    @ConfigProperty(name = "sislogica.parser.grpc.deadline-ms", defaultValue = "2000")
    long deadlineMs = 2000L;

    private final ValidadorEquivalenciaDomainService fallbackValidador;

    public GrpcLogicParserAdapter() {
        this.fallbackValidador = new ValidadorEquivalenciaDomainService();
    }

    public GrpcLogicParserAdapter(
            LogicParserServiceGrpc.LogicParserServiceBlockingStub parserStub,
            ValidadorEquivalenciaDomainService fallbackValidador,
            long deadlineMs
    ) {
        this.parserStub = parserStub;
        this.fallbackValidador = fallbackValidador != null
                ? fallbackValidador
                : new ValidadorEquivalenciaDomainService();
        this.deadlineMs = deadlineMs > 0 ? deadlineMs : 2000L;
    }

    @Override
    public ResultadoParseExpressao analisarExpressao(String expressao) {
        if (expressao == null || expressao.isBlank()) {
            throw new IllegalArgumentException("A fórmula proposicional não pode ser vazia.");
        }
        String limpa = expressao.trim();

        if (parserStub == null) {
            return fallbackValidador.analisarExpressao(limpa);
        }

        try {
            ParseExpressionRequest request = ParseExpressionRequest.newBuilder()
                    .setExpression(limpa)
                    .build();

            ParseExpressionResponse response = parserStub
                    .withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                    .parseExpression(request);

            return new ResultadoParseExpressao(
                    limpa,
                    response.getValid(),
                    List.copyOf(response.getVariablesList()),
                    response.getAstJson()
            );
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.INVALID_ARGUMENT) {
                throw new IllegalArgumentException(formatarMensagemInvalida(e), e);
            }
            LOG.warnf(
                    "Microsserviço Go gRPC indisponível ou prazo excedido (%s: %s). Executando fallback local para ParseExpression.",
                    e.getStatus().getCode(),
                    e.getStatus().getDescription()
            );
            return fallbackValidador.analisarExpressao(limpa);
        }
    }

    @Override
    public ResultadoEquivalencia validarEquivalencia(String formulaA, String formulaB) {
        if (formulaA == null || formulaA.isBlank()) {
            throw new IllegalArgumentException("A fórmula A é obrigatória.");
        }
        if (formulaB == null || formulaB.isBlank()) {
            throw new IllegalArgumentException("A fórmula B é obrigatória.");
        }

        String aLimpa = formulaA.trim();
        String bLimpa = formulaB.trim();

        if (parserStub == null) {
            return fallbackValidador.validarEquivalencia(aLimpa, bLimpa);
        }

        try {
            ValidateEquivalenceRequest request = ValidateEquivalenceRequest.newBuilder()
                    .setFormulaA(aLimpa)
                    .setFormulaB(bLimpa)
                    .build();

            ValidateEquivalenceResponse response = parserStub
                    .withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                    .validateEquivalence(request);

            List<String> variaveis = List.copyOf(response.getVariablesList());

            Map<String, Boolean> contraexemplo = null;
            if (!response.getEquivalent() && !response.getCounterexampleMap().isEmpty()) {
                contraexemplo = ordenarValoracao(variaveis, response.getCounterexampleMap());
            }

            List<LinhaTabelaVerdade> tabela = new ArrayList<>(response.getTruthTableCount());
            for (TruthTableRow row : response.getTruthTableList()) {
                tabela.add(new LinhaTabelaVerdade(
                        ordenarValoracao(variaveis, row.getValuationMap()),
                        row.getResultA(),
                        row.getResultB(),
                        row.getEquivalent()
                ));
            }

            return new ResultadoEquivalencia(
                    aLimpa,
                    bLimpa,
                    response.getEquivalent(),
                    variaveis,
                    contraexemplo,
                    tabela
            );
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.INVALID_ARGUMENT) {
                throw new IllegalArgumentException(formatarMensagemInvalida(e), e);
            }
            LOG.warnf(
                    "Microsserviço Go gRPC indisponível ou prazo excedido (%s: %s). Executando degradação graciosa (fallback local) para ValidateEquivalence.",
                    e.getStatus().getCode(),
                    e.getStatus().getDescription()
            );
            return fallbackValidador.validarEquivalencia(aLimpa, bLimpa);
        }
    }

    private static Map<String, Boolean> ordenarValoracao(List<String> variaveis, Map<String, Boolean> origem) {
        Map<String, Boolean> ordenado = new LinkedHashMap<>();
        for (String var : variaveis) {
            if (origem.containsKey(var)) {
                ordenado.put(var, origem.get(var));
            }
        }
        for (Map.Entry<String, Boolean> entry : origem.entrySet()) {
            ordenado.putIfAbsent(entry.getKey(), entry.getValue());
        }
        return ordenado;
    }

    private static String formatarMensagemInvalida(StatusRuntimeException e) {
        String descricao = e.getStatus().getDescription();
        if (descricao == null || descricao.isBlank()) {
            return "Fórmula proposicional sintaticamente inválida.";
        }
        return descricao.replace("parêntese", "Parêntese");
    }
}
