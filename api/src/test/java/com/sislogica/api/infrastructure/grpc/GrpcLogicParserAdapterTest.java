package com.sislogica.api.infrastructure.grpc;

import com.sislogica.api.domain.logic.ValidadorEquivalenciaDomainService;
import com.sislogica.api.domain.model.ResultadoEquivalencia;
import com.sislogica.api.domain.model.ResultadoParseExpressao;
import com.sislogica.api.parser.v1.LogicParserServiceGrpc;
import com.sislogica.api.parser.v1.ParseExpressionRequest;
import com.sislogica.api.parser.v1.ParseExpressionResponse;
import com.sislogica.api.parser.v1.TruthTableRow;
import com.sislogica.api.parser.v1.ValidateEquivalenceRequest;
import com.sislogica.api.parser.v1.ValidateEquivalenceResponse;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.Deadline;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes automatizados de integração da camada gRPC (T6 / Issue 06).
 *
 * Verifica a comunicação pela pilha gRPC (MethodDescriptor + Marshaller Protobuf + Stub + ServiceImplBase),
 * propagação obrigatória de deadline (withDeadlineAfter), tradução de INVALID_ARGUMENT
 * e degradação graciosa (fallback local) sob DEADLINE_EXCEEDED e UNAVAILABLE.
 */
class GrpcLogicParserAdapterTest {

    private Channel channel;
    private final AtomicBoolean deadlineRecebidoNoServidor = new AtomicBoolean(false);
    private final AtomicBoolean servidorAtivo = new AtomicBoolean(true);
    private final AtomicLong atrasoSimuladoMs = new AtomicLong(0);
    private final ValidadorEquivalenciaDomainService motorDominio = new ValidadorEquivalenciaDomainService();

    @BeforeEach
    void setUp() {
        deadlineRecebidoNoServidor.set(false);
        servidorAtivo.set(true);
        atrasoSimuladoMs.set(0);

        LogicParserServiceGrpc.LogicParserServiceImplBase servicoGoSimulado =
                new LogicParserServiceGrpc.LogicParserServiceImplBase() {
                    @Override
                    public void parseExpression(
                            ParseExpressionRequest request,
                            StreamObserver<ParseExpressionResponse> responseObserver
                    ) {
                        try {
                            ResultadoParseExpressao parsed = motorDominio.analisarExpressao(request.getExpression());
                            ParseExpressionResponse response = ParseExpressionResponse.newBuilder()
                                    .setValid(parsed.valida())
                                    .addAllVariables(parsed.variaveis())
                                    .setAstJson(parsed.astJson())
                                    .build();
                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        } catch (IllegalArgumentException e) {
                            responseObserver.onError(
                                    Status.INVALID_ARGUMENT
                                            .withDescription(e.getMessage())
                                            .asRuntimeException()
                            );
                        }
                    }

                    @Override
                    public void validateEquivalence(
                            ValidateEquivalenceRequest request,
                            StreamObserver<ValidateEquivalenceResponse> responseObserver
                    ) {
                        try {
                            ResultadoEquivalencia res = motorDominio.validarEquivalencia(
                                    request.getFormulaA(),
                                    request.getFormulaB()
                            );

                            ValidateEquivalenceResponse.Builder builder = ValidateEquivalenceResponse.newBuilder()
                                    .setEquivalent(res.equivalentes())
                                    .addAllVariables(res.variaveis());

                            if (res.contraexemplo() != null) {
                                builder.putAllCounterexample(res.contraexemplo());
                            }

                            res.tabelaVerdade().forEach(linha -> builder.addTruthTable(
                                    TruthTableRow.newBuilder()
                                            .putAllValuation(linha.valoracao())
                                            .setResultA(linha.resultadoA())
                                            .setResultB(linha.resultadoB())
                                            .setEquivalent(linha.equivalente())
                                            .build()
                            ));

                            responseObserver.onNext(builder.build());
                            responseObserver.onCompleted();
                        } catch (IllegalArgumentException e) {
                            responseObserver.onError(
                                    Status.INVALID_ARGUMENT
                                            .withDescription(e.getMessage())
                                            .asRuntimeException()
                            );
                        }
                    }
                };

        channel = new Channel() {
            @Override
            public String authority() {
                return "localhost:50051";
            }

            @Override
            public <RequestT, ResponseT> ClientCall<RequestT, ResponseT> newCall(
                    MethodDescriptor<RequestT, ResponseT> methodDescriptor,
                    CallOptions callOptions
            ) {
                return new ClientCall<>() {
                    private Listener<ResponseT> responseListener;
                    private RequestT requestMsg;

                    @Override
                    public void start(Listener<ResponseT> listener, Metadata headers) {
                        this.responseListener = listener;
                    }

                    @Override
                    public void request(int numMessages) {
                    }

                    @Override
                    public void cancel(String message, Throwable cause) {
                    }

                    @Override
                    public void halfClose() {
                        Deadline deadline = callOptions.getDeadline();
                        deadlineRecebidoNoServidor.set(deadline != null);

                        if (!servidorAtivo.get()) {
                            responseListener.onClose(
                                    Status.UNAVAILABLE.withDescription("Connection refused: parser service offline"),
                                    new Metadata()
                            );
                            return;
                        }

                        long atraso = atrasoSimuladoMs.get();
                        if (deadline != null && atraso > deadline.timeRemaining(TimeUnit.MILLISECONDS)) {
                            responseListener.onClose(
                                    Status.DEADLINE_EXCEEDED.withDescription("deadline exceeded after " + atraso + "ms"),
                                    new Metadata()
                            );
                            return;
                        }

                        // Serializa e desserializa via Marshaller Protobuf para validar o contrato binário na pilha gRPC
                        InputStream wireRequest = methodDescriptor.streamRequest(requestMsg);
                        RequestT decodedRequest = methodDescriptor.parseRequest(wireRequest);

                        StreamObserver<Object> observer = new StreamObserver<>() {
                            @Override
                            @SuppressWarnings("unchecked")
                            public void onNext(Object value) {
                                InputStream wireResp = methodDescriptor.streamResponse((ResponseT) value);
                                ResponseT decodedResp = methodDescriptor.parseResponse(wireResp);
                                responseListener.onMessage(decodedResp);
                            }

                            @Override
                            public void onError(Throwable t) {
                                if (t instanceof StatusRuntimeException sre) {
                                    responseListener.onClose(sre.getStatus(), new Metadata());
                                } else {
                                    responseListener.onClose(Status.INTERNAL.withCause(t), new Metadata());
                                }
                            }

                            @Override
                            public void onCompleted() {
                                responseListener.onClose(Status.OK, new Metadata());
                            }
                        };

                        if (methodDescriptor.getFullMethodName().endsWith("/ParseExpression")) {
                            servicoGoSimulado.parseExpression(
                                    (ParseExpressionRequest) decodedRequest,
                                    (StreamObserver<ParseExpressionResponse>) (StreamObserver<?>) observer
                            );
                        } else if (methodDescriptor.getFullMethodName().endsWith("/ValidateEquivalence")) {
                            servicoGoSimulado.validateEquivalence(
                                    (ValidateEquivalenceRequest) decodedRequest,
                                    (StreamObserver<ValidateEquivalenceResponse>) (StreamObserver<?>) observer
                            );
                        } else {
                            responseListener.onClose(Status.UNIMPLEMENTED, new Metadata());
                        }
                    }

                    @Override
                    public void sendMessage(RequestT message) {
                        this.requestMsg = message;
                    }
                };
            }
        };
    }

    @Test
    @DisplayName("Deve chamar ParseExpression via gRPC com deadline obrigatório e retornar AST")
    void deveChamarParseExpressionViaGrpcComDeadline() {
        LogicParserServiceGrpc.LogicParserServiceBlockingStub stub = LogicParserServiceGrpc.newBlockingStub(channel);
        GrpcLogicParserAdapter adapter = new GrpcLogicParserAdapter(stub, motorDominio, 1500L);

        ResultadoParseExpressao resultado = adapter.analisarExpressao("(P & Q) -> R");

        assertTrue(deadlineRecebidoNoServidor.get(), "O cliente gRPC deve enviar deadline (withDeadlineAfter) na chamada");
        assertTrue(resultado.valida());
        assertEquals(List.of("P", "Q", "R"), resultado.variaveis());
        assertTrue(resultado.astJson().contains("\"operator\":\"IMPLIES\""));
    }

    @Test
    @DisplayName("Deve chamar ValidateEquivalence via gRPC com deadline obrigatório e retornar tabela-verdade e contraexemplo")
    void deveChamarValidateEquivalenceViaGrpcComDeadline() {
        LogicParserServiceGrpc.LogicParserServiceBlockingStub stub = LogicParserServiceGrpc.newBlockingStub(channel);
        GrpcLogicParserAdapter adapter = new GrpcLogicParserAdapter(stub, motorDominio, 1500L);

        ResultadoEquivalencia deMorgan = adapter.validarEquivalencia("~(P ^ Q)", "~P v ~Q");
        assertTrue(deadlineRecebidoNoServidor.get());
        assertTrue(deMorgan.equivalentes());
        assertNull(deMorgan.contraexemplo());
        assertEquals(4, deMorgan.tabelaVerdade().size());

        ResultadoEquivalencia naoEquivalente = adapter.validarEquivalencia("P -> Q", "Q -> P");
        assertFalse(naoEquivalente.equivalentes());
        assertEquals(Map.of("P", true, "Q", false), naoEquivalente.contraexemplo());
    }

    @Test
    @DisplayName("Deve traduzir Status.INVALID_ARGUMENT do gRPC em IllegalArgumentException (HTTP 400)")
    void deveTraduzirInvalidArgumentEmIllegalArgumentException() {
        LogicParserServiceGrpc.LogicParserServiceBlockingStub stub = LogicParserServiceGrpc.newBlockingStub(channel);
        GrpcLogicParserAdapter adapter = new GrpcLogicParserAdapter(stub, motorDominio, 1500L);

        IllegalArgumentException exParse = assertThrows(
                IllegalArgumentException.class,
                () -> adapter.analisarExpressao("(P -> Q")
        );
        assertTrue(exParse.getMessage().contains("Parêntese"));

        IllegalArgumentException exEq = assertThrows(
                IllegalArgumentException.class,
                () -> adapter.validarEquivalencia("(P -> Q", "~P v Q")
        );
        assertTrue(exEq.getMessage().contains("Parêntese"));
    }

    @Test
    @DisplayName("Deve degradar graciosamente para o fallback local quando o prazo gRPC expirar (DEADLINE_EXCEEDED)")
    void deveDegradarParaFallbackLocalQuandoDeadlineExpirar() {
        atrasoSimuladoMs.set(500L);
        LogicParserServiceGrpc.LogicParserServiceBlockingStub stub = LogicParserServiceGrpc.newBlockingStub(channel);
        GrpcLogicParserAdapter adapter = new GrpcLogicParserAdapter(stub, motorDominio, 50L);

        ResultadoEquivalencia resultado = adapter.validarEquivalencia("P -> Q", "~P v Q");

        assertTrue(deadlineRecebidoNoServidor.get());
        assertTrue(resultado.equivalentes(), "Mesmo com DEADLINE_EXCEEDED no gRPC, o fallback local deve responder com sucesso");
        assertEquals(List.of("P", "Q"), resultado.variaveis());
        assertEquals(4, resultado.tabelaVerdade().size());
    }

    @Test
    @DisplayName("Deve degradar graciosamente para o fallback local quando o serviço Go estiver indisponível (UNAVAILABLE)")
    void deveDegradarParaFallbackLocalQuandoServicoGoIndisponivel() {
        servidorAtivo.set(false);

        LogicParserServiceGrpc.LogicParserServiceBlockingStub stub = LogicParserServiceGrpc.newBlockingStub(channel);
        GrpcLogicParserAdapter adapter = new GrpcLogicParserAdapter(stub, motorDominio, 500L);

        ResultadoParseExpressao parseRes = adapter.analisarExpressao("~(P ^ Q)");
        assertTrue(parseRes.valida());
        assertEquals(List.of("P", "Q"), parseRes.variaveis());

        ResultadoEquivalencia eqRes = adapter.validarEquivalencia("~(P ^ Q)", "~P v ~Q");
        assertTrue(eqRes.equivalentes());
        assertEquals(4, eqRes.tabelaVerdade().size());
    }
}
