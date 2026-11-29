package com.sislogica.api.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;

@QuarkusTest
public class ExercicioResourceTest {

    private Long criarExercicioAuxiliar(Map<String, Object> payload) {
        Response response = given()
                .contentType(ContentType.JSON)
                .body(payload)
        .when()
                .post("/api/v1/exercicios")
        .then()
                .statusCode(201)
                .header("Location", containsString("/api/v1/exercicios/"))
                .body("id", notNullValue())
                .body("gabarito", nullValue())
                .extract()
                .response();

        return response.jsonPath().getLong("id");
    }

    private void removerExercicioAuxiliar(Long id) {
        if (id != null) {
            given()
                    .pathParam("id", id)
            .when()
                    .delete("/api/v1/exercicios/{id}");
        }
    }

    @Test
    @DisplayName("Fluxo completo: cadastro -> listagem -> submissão errada e certa -> histórico (Múltipla Escolha)")
    public void testFluxoCompletoMultiplaEscolha() {
        Long exercicioId = criarExercicioAuxiliar(Map.of(
                "titulo", "Identificação de Modus Tollens",
                "enunciado", "A partir de P -> Q e ~Q, qual conclusão é válida?",
                "tipo", "MULTIPLA_ESCOLHA",
                "alternativas", List.of("A) P", "B) ~P", "C) Q"),
                "gabarito", "B",
                "explicacao", "Por Modus Tollens, negar o consequente implica negar o antecedente (~P).",
                "pontuacaoMaxima", 10
        ));

        try {
            // 1. Listagem de exercícios
            given()
                    .queryParam("tipo", "MULTIPLA_ESCOLHA")
                    .queryParam("pagina", 0)
                    .queryParam("tamanho", 20)
            .when()
                    .get("/api/v1/exercicios")
            .then()
                    .statusCode(200)
                    .body("id", hasItem(exercicioId.intValue()));

            // 2. Submissão incorreta
            given()
                    .contentType(ContentType.JSON)
                    .pathParam("id", exercicioId)
                    .body(Map.of(
                            "alunoIdentificador", "aluno-integracao-1",
                            "resposta", "A"
                    ))
            .when()
                    .post("/api/v1/exercicios/{id}/submeter")
            .then()
                    .statusCode(201)
                    .header("Location", containsString("/api/v1/exercicios/" + exercicioId + "/submissoes/"))
                    .body("correto", equalTo(false))
                    .body("pontuacaoObtida", equalTo(0))
                    .body("pontuacaoMaxima", equalTo(10))
                    .body("explicacao", containsString("Resposta incorreta"))
                    .body("passosResolucao", hasSize(3));

            // 3. Submissão correta
            Response submissaoCerta = given()
                    .contentType(ContentType.JSON)
                    .pathParam("id", exercicioId)
                    .body(Map.of(
                            "alunoIdentificador", "aluno-integracao-1",
                            "resposta", "B"
                    ))
            .when()
                    .post("/api/v1/exercicios/{id}/submeter")
            .then()
                    .statusCode(201)
                    .body("correto", equalTo(true))
                    .body("pontuacaoObtida", equalTo(10))
                    .body("explicacao", containsString("Resposta correta"))
                    .extract()
                    .response();

            Long submissaoId = submissaoCerta.jsonPath().getLong("submissaoId");

            // 4. Consulta à submissão específica e ao histórico
            given()
                    .pathParam("id", exercicioId)
                    .pathParam("submissaoId", submissaoId)
            .when()
                    .get("/api/v1/exercicios/{id}/submissoes/{submissaoId}")
            .then()
                    .statusCode(200)
                    .body("submissaoId", equalTo(submissaoId.intValue()))
                    .body("correto", equalTo(true));

            given()
                    .pathParam("id", exercicioId)
                    .queryParam("aluno", "aluno-integracao-1")
            .when()
                    .get("/api/v1/exercicios/{id}/submissoes")
            .then()
                    .statusCode(200)
                    .body("$", hasSize(2));
        } finally {
            removerExercicioAuxiliar(exercicioId);
        }
    }

    @Test
    @DisplayName("POST /api/v1/exercicios/{id}/submeter: correção automática de Tabela-Verdade")
    public void testSubmissaoTabelaVerdade() {
        Long exercicioId = criarExercicioAuxiliar(Map.of(
                "titulo", "Tabela-Verdade da Conjunção",
                "enunciado", "Preencha a coluna resultado para P ^ Q.",
                "tipo", "TABELA_VERDADE",
                "gabarito", "P ^ Q",
                "explicacao", "A conjunção P ^ Q só é verdadeira quando ambas P e Q são verdadeiras.",
                "pontuacaoMaxima", 15
        ));

        try {
            given()
                    .contentType(ContentType.JSON)
                    .pathParam("id", exercicioId)
                    .body(Map.of(
                            "alunoIdentificador", "aluno-tv-1",
                            "tabelaVerdade", List.of(true, false, false, false)
                    ))
            .when()
                    .post("/api/v1/exercicios/{id}/submeter")
            .then()
                    .statusCode(201)
                    .body("correto", equalTo(true))
                    .body("pontuacaoObtida", equalTo(15))
                    .body("respostaSubmetida", equalTo("V,F,F,F"));

            given()
                    .contentType(ContentType.JSON)
                    .pathParam("id", exercicioId)
                    .body(Map.of(
                            "alunoIdentificador", "aluno-tv-1",
                            "resposta", "V,V,F,F"
                    ))
            .when()
                    .post("/api/v1/exercicios/{id}/submeter")
            .then()
                    .statusCode(201)
                    .body("correto", equalTo(false))
                    .body("pontuacaoObtida", equalTo(0))
                    .body("explicacao", containsString("Linha 2"));
        } finally {
            removerExercicioAuxiliar(exercicioId);
        }
    }

    @Test
    @DisplayName("POST /api/v1/exercicios/{id}/submeter: correção automática de Equivalência Lógica")
    public void testSubmissaoEquivalenciaLogica() {
        Long exercicioId = criarExercicioAuxiliar(Map.of(
                "titulo", "Lei de De Morgan",
                "enunciado", "Forneça uma fórmula equivalente a ~(P ^ Q).",
                "tipo", "EQUIVALENCIA",
                "gabarito", "~(P ^ Q)",
                "explicacao", "Pela Lei de De Morgan, ~(P ^ Q) equivale a ~P v ~Q.",
                "pontuacaoMaxima", 20
        ));

        try {
            given()
                    .contentType(ContentType.JSON)
                    .pathParam("id", exercicioId)
                    .body(Map.of(
                            "alunoIdentificador", "aluno-eq-1",
                            "resposta", "~P v ~Q"
                    ))
            .when()
                    .post("/api/v1/exercicios/{id}/submeter")
            .then()
                    .statusCode(201)
                    .body("correto", equalTo(true))
                    .body("pontuacaoObtida", equalTo(20))
                    .body("passosResolucao.size()", greaterThanOrEqualTo(4));

            given()
                    .contentType(ContentType.JSON)
                    .pathParam("id", exercicioId)
                    .body(Map.of(
                            "alunoIdentificador", "aluno-eq-1",
                            "resposta", "P v Q"
                    ))
            .when()
                    .post("/api/v1/exercicios/{id}/submeter")
            .then()
                    .statusCode(201)
                    .body("correto", equalTo(false))
                    .body("pontuacaoObtida", equalTo(0))
                    .body("explicacao", containsString("Contraexemplo"));
        } finally {
            removerExercicioAuxiliar(exercicioId);
        }
    }

    @Test
    @DisplayName("POST /api/v1/exercicios/{id}/submeter: deve retornar 404 para exercício inexistente e 400 Problem Details para payload inválido")
    public void testErrosSubmissao() {
        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 999999L)
                .body(Map.of(
                        "alunoIdentificador", "aluno-404",
                        "resposta", "A"
                ))
        .when()
                .post("/api/v1/exercicios/{id}/submeter")
        .then()
                .statusCode(404);

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 1L)
                .body("{}")
        .when()
                .post("/api/v1/exercicios/{id}/submeter")
        .then()
                .statusCode(400)
                .contentType(containsString("application/problem+json"))
                .body("status", equalTo(400))
                .body("violations.size()", greaterThan(0));
    }
}
