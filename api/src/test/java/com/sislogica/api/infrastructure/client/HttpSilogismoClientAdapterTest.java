package com.sislogica.api.infrastructure.client;

import com.sislogica.api.domain.model.Proposicao;
import com.sislogica.api.domain.model.Quantificador;
import com.sislogica.api.domain.model.SilogismoDetalhe;
import com.sislogica.api.domain.model.Termo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HttpSilogismoClientAdapterTest {

    private HttpSilogismoClientAdapter adapter;

    @BeforeEach
    void setUp() {
        // Aponta para portas inexistentes para exercitar e validar a resiliência e degradação graciosa
        adapter = new HttpSilogismoClientAdapter("http://127.0.0.1:59998", "http://127.0.0.1:59997", 100);
    }

    @Test
    @DisplayName("Deve analisar silogismo Barbara (1ª figura) com sucesso via degradação graciosa")
    void deveAnalisarBarbaraComSucesso() {
        Proposicao maior = new Proposicao(Quantificador.A, Termo.M, Termo.T);
        Proposicao menor = new Proposicao(Quantificador.A, Termo.t, Termo.M);
        Proposicao conc = new Proposicao(Quantificador.A, Termo.t, Termo.T);

        SilogismoDetalhe detalhe = adapter.analisar(maior, menor, conc);

        assertNotNull(detalhe);
        assertTrue(detalhe.isValido());
        assertEquals("AAA-1", detalhe.getModo());
        assertEquals("Barbara", detalhe.getNome());
        assertFalse(detalhe.isReduzivel());
        assertNull(detalhe.getReducao());
        assertTrue(detalhe.getErros().isEmpty());
    }

    @Test
    @DisplayName("Deve analisar Cesare (2ª figura) marcando como reduzível para Celarent")
    void deveAnalisarCesareComReducaoParaCelarent() {
        Proposicao maior = new Proposicao(Quantificador.E, Termo.T, Termo.M);
        Proposicao menor = new Proposicao(Quantificador.A, Termo.t, Termo.M);
        Proposicao conc = new Proposicao(Quantificador.E, Termo.t, Termo.T);

        SilogismoDetalhe detalhe = adapter.analisar(maior, menor, conc);

        assertNotNull(detalhe);
        assertTrue(detalhe.isValido());
        assertEquals("EAE-2", detalhe.getModo());
        assertEquals("Cesare", detalhe.getNome());
        assertTrue(detalhe.isReduzivel());
        assertNotNull(detalhe.getReducao());
        assertEquals("EAE-1", detalhe.getReducao().getModo());
        assertEquals("Celarent", detalhe.getReducao().getNome());
        assertEquals(Termo.M, detalhe.getReducao().getProposicaoMaior().getSujeito());
        assertEquals(Termo.T, detalhe.getReducao().getProposicaoMaior().getPredicado());
        assertEquals(Termo.t, detalhe.getReducao().getProposicaoMenor().getSujeito());
        assertEquals(Termo.M, detalhe.getReducao().getProposicaoMenor().getPredicado());
        assertEquals(Termo.t, detalhe.getReducao().getConclusao().getSujeito());
        assertEquals(Termo.T, detalhe.getReducao().getConclusao().getPredicado());
    }

    @Test
    @DisplayName("Deve analisar silogismo inválido retornando valido=false com lista de erros")
    void deveAnalisarSilogismoInvalidoComErros() {
        // Modo inexistente / inválido
        Proposicao maior = new Proposicao(Quantificador.O, Termo.T, Termo.M);
        Proposicao menor = new Proposicao(Quantificador.O, Termo.t, Termo.M);
        Proposicao conc = new Proposicao(Quantificador.A, Termo.t, Termo.T);

        SilogismoDetalhe detalhe = adapter.analisar(maior, menor, conc);

        assertNotNull(detalhe);
        assertFalse(detalhe.isValido());
        assertFalse(detalhe.isReduzivel());
        assertNull(detalhe.getReducao());
        assertFalse(detalhe.getErros().isEmpty());
    }

    @Test
    @DisplayName("Deve retornar null se alguma proposição for nula")
    void deveRetornarNullSeProposicaoNula() {
        assertNull(adapter.analisar(null, null, null));
    }

    @Test
    @DisplayName("Deve desserializar resposta JSON do microsserviço de redução preservando estritamente t e T")
    void deveDesserializarRespostaJsonPreservandoTermos() throws Exception {
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress(0), 0);
        int port = server.getAddress().getPort();

        server.createContext("/validate", exchange -> {
            String resp = """
                {
                  "valid": true,
                  "figure": 2,
                  "mood": "EAE-2",
                  "traditional_name": "Cesare",
                  "fallacies": []
                }
                """;
            byte[] bytes = resp.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        server.createContext("/reduce", exchange -> {
            String resp = """
                {
                  "reducible": true,
                  "target_mood": "EAE-1",
                  "target_name": "Celarent",
                  "reduced_syllogism": {
                    "major": {"quantifier": "E", "subject": "M", "predicate": "T"},
                    "minor": {"quantifier": "A", "subject": "t", "predicate": "M"},
                    "conclusion": {"quantifier": "E", "subject": "t", "predicate": "T"}
                  }
                }
                """;
            byte[] bytes = resp.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        server.start();

        try {
            HttpSilogismoClientAdapter realAdapter = new HttpSilogismoClientAdapter("http://127.0.0.1:" + port, "http://127.0.0.1:" + port, 1000);
            Proposicao maior = new Proposicao(Quantificador.E, Termo.T, Termo.M);
            Proposicao menor = new Proposicao(Quantificador.A, Termo.t, Termo.M);
            Proposicao conc = new Proposicao(Quantificador.E, Termo.t, Termo.T);

            SilogismoDetalhe detalhe = realAdapter.analisar(maior, menor, conc);

            assertNotNull(detalhe);
            assertTrue(detalhe.isValido());
            assertEquals("EAE-2", detalhe.getModo());
            assertEquals("Cesare", detalhe.getNome());
            assertTrue(detalhe.isReduzivel());
            assertNotNull(detalhe.getReducao());
            assertEquals("EAE-1", detalhe.getReducao().getModo());
            assertEquals("Celarent", detalhe.getReducao().getNome());

            // Verifica preservação estrita de t (menor) e T (maior)
            assertEquals(Termo.M, detalhe.getReducao().getProposicaoMaior().getSujeito());
            assertEquals(Termo.T, detalhe.getReducao().getProposicaoMaior().getPredicado());
            assertEquals(Termo.t, detalhe.getReducao().getProposicaoMenor().getSujeito());
            assertEquals(Termo.M, detalhe.getReducao().getProposicaoMenor().getPredicado());
            assertEquals(Termo.t, detalhe.getReducao().getConclusao().getSujeito());
            assertEquals(Termo.T, detalhe.getReducao().getConclusao().getPredicado());
        } finally {
            server.stop(0);
        }
    }
}
