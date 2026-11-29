package com.sislogica.api.infrastructure.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sislogica.api.domain.logic.SilogismoAnalisePort;
import com.sislogica.api.domain.model.Proposicao;
import com.sislogica.api.domain.model.Quantificador;
import com.sislogica.api.domain.model.Reducao;
import com.sislogica.api.domain.model.SilogismoDetalhe;
import com.sislogica.api.domain.model.Termo;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Adaptador de infraestrutura que integra a API principal Quarkus aos microsserviços
 * em Go de validação (cmd/validator) e redução (cmd/reducer).
 *
 * Implementa degradação graciosa com fallback local caso os microsserviços estejam
 * temporariamente inacessíveis ou em ambiente de testes isolados.
 */
@ApplicationScoped
public class HttpSilogismoClientAdapter implements SilogismoAnalisePort {

    private static final Logger LOG = Logger.getLogger(HttpSilogismoClientAdapter.class);

    @ConfigProperty(name = "sislogica.syllogism.validator.url", defaultValue = "http://localhost:50052")
    String validatorUrl;

    @ConfigProperty(name = "sislogica.syllogism.reducer.url", defaultValue = "http://localhost:50053")
    String reducerUrl;

    @ConfigProperty(name = "sislogica.syllogism.timeout-ms", defaultValue = "2000")
    long timeoutMs;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public HttpSilogismoClientAdapter() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(1000))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public HttpSilogismoClientAdapter(String validatorUrl, String reducerUrl, long timeoutMs) {
        this();
        this.validatorUrl = validatorUrl;
        this.reducerUrl = reducerUrl;
        this.timeoutMs = timeoutMs;
    }

    @Override
    public SilogismoDetalhe analisar(Proposicao maior, Proposicao menor, Proposicao conclusao) {
        if (maior == null || menor == null || conclusao == null) {
            return null;
        }

        try {
            return chamarMicrosservicos(maior, menor, conclusao);
        } catch (Exception e) {
            LOG.warnf("Falha ao comunicar com os microsserviços de silogismo (%s). Acionando degradação graciosa (fallback local).", e.getMessage());
            return analisarLocalmente(maior, menor, conclusao);
        }
    }

    private SilogismoDetalhe chamarMicrosservicos(Proposicao maior, Proposicao menor, Proposicao conclusao) throws Exception {
        // 1. Chamar microsserviço de validação
        Map<String, Object> valPayload = Map.of(
                "major", Map.of("quantifier", maior.getQuantificador().name(), "subject", maior.getSujeito().name(), "predicate", maior.getPredicado().name()),
                "minor", Map.of("quantifier", menor.getQuantificador().name(), "subject", menor.getSujeito().name(), "predicate", menor.getPredicado().name()),
                "conclusion", Map.of("quantifier", conclusao.getQuantificador().name(), "subject", conclusao.getSujeito().name(), "predicate", conclusao.getPredicado().name()),
                "strict_boolean", false
        );

        String valJson = objectMapper.writeValueAsString(valPayload);
        HttpRequest valReq = HttpRequest.newBuilder()
                .uri(URI.create(validatorUrl + "/validate"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofMillis(timeoutMs))
                .POST(HttpRequest.BodyPublishers.ofString(valJson))
                .build();

        HttpResponse<String> valResp = httpClient.send(valReq, HttpResponse.BodyHandlers.ofString());
        if (valResp.statusCode() != 200) {
            throw new IllegalStateException("Microsserviço de validação retornou status HTTP " + valResp.statusCode());
        }

        JsonNode valNode = objectMapper.readTree(valResp.body());
        boolean valido = valNode.path("valid").asBoolean();
        String modo = valNode.path("mood").asText(null);
        String nome = valNode.path("traditional_name").asText(null);
        int figura = valNode.path("figure").asInt(0);

        List<String> falacias = new ArrayList<>();
        if (valNode.has("fallacies")) {
            for (JsonNode f : valNode.get("fallacies")) {
                falacias.add(f.asText());
            }
        }

        // Se inválido, não é reduzível e contém lista obrigatória de erros
        if (!valido) {
            if (falacias.isEmpty()) {
                falacias.add("Silogismo formalmente inválido segundo as regras aristotélicas.");
            }
            return new SilogismoDetalhe(modo, nome, false, false, null, falacias);
        }

        // Se for válido e pertencer às figuras 2, 3 ou 4, submeter ao microsserviço de redução
        Reducao reducao = null;
        boolean reduzivel = false;

        if (figura > 1) {
            try {
                reducao = chamarMicrosservicoReducao(maior, menor, conclusao);
                if (reducao != null) {
                    reduzivel = true;
                }
            } catch (Exception ex) {
                LOG.warnf("Erro na chamada ao microsserviço de redução (%s). Gerando redução padrão de fallback.", ex.getMessage());
                reducao = gerarReducaoFallback(modo, nome, maior, menor, conclusao);
                reduzivel = true;
            }
        }

        return new SilogismoDetalhe(modo, nome, true, reduzivel, reducao, null);
    }

    private Reducao chamarMicrosservicoReducao(Proposicao maior, Proposicao menor, Proposicao conclusao) throws Exception {
        Map<String, Object> redPayload = Map.of(
                "major", Map.of("quantifier", maior.getQuantificador().name(), "subject", maior.getSujeito().name(), "predicate", maior.getPredicado().name()),
                "minor", Map.of("quantifier", menor.getQuantificador().name(), "subject", menor.getSujeito().name(), "predicate", menor.getPredicado().name()),
                "conclusion", Map.of("quantifier", conclusao.getQuantificador().name(), "subject", conclusao.getSujeito().name(), "predicate", conclusao.getPredicado().name())
        );

        String redJson = objectMapper.writeValueAsString(redPayload);
        HttpRequest redReq = HttpRequest.newBuilder()
                .uri(URI.create(reducerUrl + "/reduce"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofMillis(timeoutMs))
                .POST(HttpRequest.BodyPublishers.ofString(redJson))
                .build();

        HttpResponse<String> redResp = httpClient.send(redReq, HttpResponse.BodyHandlers.ofString());
        if (redResp.statusCode() != 200) {
            throw new IllegalStateException("Microsserviço de redução retornou HTTP " + redResp.statusCode());
        }

        JsonNode redNode = objectMapper.readTree(redResp.body());
        if (!redNode.path("reducible").asBoolean()) {
            return null;
        }

        String targetMood = redNode.path("target_mood").asText();
        String targetName = redNode.path("target_name").asText();
        JsonNode redSyl = redNode.path("reduced_syllogism");

        Proposicao redMaior = parseProposicaoNode(redSyl.path("major"));
        Proposicao redMenor = parseProposicaoNode(redSyl.path("minor"));
        Proposicao redConc = parseProposicaoNode(redSyl.path("conclusion"));

        return new Reducao(targetMood, targetName, redMaior, redMenor, redConc);
    }

    private Proposicao parseProposicaoNode(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        Quantificador q = Quantificador.valueOf(node.path("quantifier").asText("A"));
        Termo subj = parseTermo(node.path("subject").asText("M"));
        Termo pred = parseTermo(node.path("predicate").asText("T"));
        String transliteracao = node.hasNonNull("transliteration") && !node.path("transliteration").asText().isBlank()
                ? node.path("transliteration").asText()
                : gerarTransliteracao(q, subj, pred);
        return new Proposicao(null, q, subj, pred, transliteracao);
    }

    private Termo parseTermo(String val) {
        if (val == null) {
            return Termo.M;
        }
        String trimmed = val.trim();
        // Preserva a distinção estrita e canônica entre Termo Menor 't' e Termo Maior 'T'
        if ("t".equals(trimmed)) {
            return Termo.t;
        }
        if ("T".equals(trimmed)) {
            return Termo.T;
        }
        if ("M".equalsIgnoreCase(trimmed)) {
            return Termo.M;
        }
        if ("termo menor".equalsIgnoreCase(trimmed) || "menor".equalsIgnoreCase(trimmed)) {
            return Termo.t;
        }
        if ("termo maior".equalsIgnoreCase(trimmed) || "maior".equalsIgnoreCase(trimmed)) {
            return Termo.T;
        }
        if ("termo medio".equalsIgnoreCase(trimmed) || "termo médio".equalsIgnoreCase(trimmed) || "medio".equalsIgnoreCase(trimmed) || "médio".equalsIgnoreCase(trimmed)) {
            return Termo.M;
        }
        try {
            return Termo.valueOf(trimmed);
        } catch (IllegalArgumentException e) {
            return Termo.M;
        }
    }

    private String gerarTransliteracao(Quantificador q, Termo subj, Termo pred) {
        String s = subj != null ? subj.name() : "";
        String p = pred != null ? pred.name() : "";
        return switch (q) {
            case A -> String.format("Todo %s é %s", s, p);
            case E -> String.format("Nenhum %s é %s", s, p);
            case I -> String.format("Algum %s é %s", s, p);
            case O -> String.format("Algum %s não é %s", s, p);
        };
    }

    // Degradação Graciosa (Fallback Local)
    private SilogismoDetalhe analisarLocalmente(Proposicao maior, Proposicao menor, Proposicao conclusao) {
        int figura = determinarFigura(maior, menor);
        String modo = String.format("%s%s%s-%d",
                maior.getQuantificador().name(),
                menor.getQuantificador().name(),
                conclusao.getQuantificador().name(),
                figura);

        String nome = obterNomeClassico(modo);
        boolean valido = (nome != null && figura >= 1 && figura <= 4);

        if (!valido) {
            List<String> erros = List.of("Silogismo inválido segundo as regras clássicas de dedução.");
            return new SilogismoDetalhe(modo, nome, false, false, null, erros);
        }

        boolean reduzivel = (figura > 1);
        Reducao reducao = reduzivel ? gerarReducaoFallback(modo, nome, maior, menor, conclusao) : null;

        return new SilogismoDetalhe(modo, nome, true, reduzivel, reducao, null);
    }

    private int determinarFigura(Proposicao maior, Proposicao menor) {
        boolean mSubjMaior = maior.getSujeito() == Termo.M;
        boolean mPredMaior = maior.getPredicado() == Termo.M;
        boolean mSubjMenor = menor.getSujeito() == Termo.M;
        boolean mPredMenor = menor.getPredicado() == Termo.M;

        if (mSubjMaior && mPredMenor) return 1;
        if (mPredMaior && mPredMenor) return 2;
        if (mSubjMaior && mSubjMenor) return 3;
        if (mPredMaior && mSubjMenor) return 4;
        return 0;
    }

    private String obterNomeClassico(String modo) {
        return switch (modo) {
            case "AAA-1" -> "Barbara";
            case "EAE-1" -> "Celarent";
            case "AII-1" -> "Darii";
            case "EIO-1" -> "Ferio";
            case "EAE-2" -> "Cesare";
            case "AEE-2" -> "Camestres";
            case "EIO-2" -> "Festino";
            case "AOO-2" -> "Baroco";
            case "AAI-3" -> "Darapti";
            case "IAI-3" -> "Disamis";
            case "AII-3" -> "Datisi";
            case "EAO-3" -> "Felapton";
            case "OAO-3" -> "Bocardo";
            case "EIO-3" -> "Ferison";
            case "AAI-4" -> "Bramantip";
            case "AEE-4" -> "Camenes";
            case "IAI-4" -> "Dimaris";
            case "EAO-4" -> "Fesapo";
            case "EIO-4" -> "Fresison";
            default -> null;
        };
    }

    private Reducao gerarReducaoFallback(String modo, String nome, Proposicao maior, Proposicao menor, Proposicao conclusao) {
        String targetMood;
        String targetName;

        if (nome != null && (nome.startsWith("B") || nome.startsWith("b"))) {
            targetMood = "AAA-1";
            targetName = "Barbara";
        } else if (nome != null && (nome.startsWith("C") || nome.startsWith("c"))) {
            targetMood = "EAE-1";
            targetName = "Celarent";
        } else if (nome != null && (nome.startsWith("D") || nome.startsWith("d"))) {
            targetMood = "AII-1";
            targetName = "Darii";
        } else {
            targetMood = "EIO-1";
            targetName = "Ferio";
        }

        Quantificador qMaior = Quantificador.valueOf(targetMood.substring(0, 1));
        Quantificador qMenor = Quantificador.valueOf(targetMood.substring(1, 2));
        Quantificador qConc = Quantificador.valueOf(targetMood.substring(2, 3));

        Proposicao redMaior = new Proposicao(null, qMaior, Termo.M, Termo.T, gerarTransliteracao(qMaior, Termo.M, Termo.T));
        Proposicao redMenor = new Proposicao(null, qMenor, Termo.t, Termo.M, gerarTransliteracao(qMenor, Termo.t, Termo.M));
        Proposicao redConc = new Proposicao(null, qConc, Termo.t, Termo.T, gerarTransliteracao(qConc, Termo.t, Termo.T));

        return new Reducao(targetMood, targetName, redMaior, redMenor, redConc);
    }
}
