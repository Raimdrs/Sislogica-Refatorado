package com.sislogica.api.domain.logic;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.ResultadoAvaliacao;
import com.sislogica.api.domain.model.TipoExercicio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AvaliadorSubmissaoDomainServiceTest {

    private final AvaliadorSubmissaoDomainService avaliador = new AvaliadorSubmissaoDomainService();

    private Exercicio exercicioMultiplaEscolha() {
        return new Exercicio(
                1L,
                "Regra de Modus Ponens",
                "Qual regra de inferência conclui Q a partir de P -> Q e P?",
                TipoExercicio.MULTIPLA_ESCOLHA,
                List.of("A) Modus Ponens", "B) Modus Tollens", "C) Silogismo Hipotético"),
                "A",
                "Modus Ponens afirma o consequente a partir da condicional e de seu antecedente verdadeiro.",
                10,
                Instant.now()
        );
    }

    private Exercicio exercicioTabelaVerdade() {
        return new Exercicio(
                2L,
                "Tabela-Verdade da Implicação",
                "Monte a coluna final da tabela-verdade para P -> Q (ordem padrão V,V; V,F; F,V; F,F).",
                TipoExercicio.TABELA_VERDADE,
                List.of(),
                "P -> Q",
                "A implicação P -> Q só é falsa quando P é verdadeiro e Q é falso.",
                15,
                Instant.now()
        );
    }

    private Exercicio exercicioEquivalencia() {
        return new Exercicio(
                3L,
                "Primeira Lei de De Morgan",
                "Escreva uma fórmula proposicional equivalente a ~(P ^ Q).",
                TipoExercicio.EQUIVALENCIA,
                List.of(),
                "~(P ^ Q)",
                "Pela Lei de De Morgan, ~(P ^ Q) equivale a ~P v ~Q.",
                20,
                Instant.now()
        );
    }

    @Test
    @DisplayName("Múltipla escolha: deve pontuar integralmente quando a alternativa corresponde ao gabarito")
    void deveAprovarMultiplaEscolhaCorreta() {
        ResultadoAvaliacao resultado = avaliador.avaliar(exercicioMultiplaEscolha(), " a ", null);

        assertTrue(resultado.correto());
        assertEquals(10, resultado.pontuacaoObtida());
        assertEquals("a", resultado.respostaNormalizada());
        assertTrue(resultado.explicacaoFeedback().contains("Resposta correta"));
        assertEquals(3, resultado.passosResolucao().size());
    }

    @Test
    @DisplayName("Múltipla escolha: deve zerar pontuação e informar o gabarito quando a alternativa está errada")
    void deveReprovarMultiplaEscolhaIncorreta() {
        ResultadoAvaliacao resultado = avaliador.avaliar(exercicioMultiplaEscolha(), "B", null);

        assertFalse(resultado.correto());
        assertEquals(0, resultado.pontuacaoObtida());
        assertTrue(resultado.explicacaoFeedback().contains("Resposta incorreta"));
        assertTrue(resultado.explicacaoFeedback().contains("A"));
    }

    @Test
    @DisplayName("Tabela-verdade: deve aprovar resposta correta enviada como lista de booleanos")
    void deveAprovarTabelaVerdadeListaBooleana() {
        ResultadoAvaliacao resultado = avaliador.avaliar(
                exercicioTabelaVerdade(),
                null,
                List.of(true, false, true, true)
        );

        assertTrue(resultado.correto());
        assertEquals(15, resultado.pontuacaoObtida());
        assertEquals("V,F,V,V", resultado.respostaNormalizada());
        assertTrue(resultado.explicacaoFeedback().contains("Tabela-verdade correta"));
    }

    @Test
    @DisplayName("Tabela-verdade: deve aprovar resposta correta enviada em texto (V/F)")
    void deveAprovarTabelaVerdadeTexto() {
        ResultadoAvaliacao resultado = avaliador.avaliar(exercicioTabelaVerdade(), "V, F, V, V", null);

        assertTrue(resultado.correto());
        assertEquals(15, resultado.pontuacaoObtida());
    }

    @Test
    @DisplayName("Tabela-verdade: deve reprovar e apontar exatamente a linha divergente")
    void deveReprovarTabelaVerdadeIncorreta() {
        ResultadoAvaliacao resultado = avaliador.avaliar(
                exercicioTabelaVerdade(),
                null,
                List.of(true, true, true, true)
        );

        assertFalse(resultado.correto());
        assertEquals(0, resultado.pontuacaoObtida());
        assertTrue(resultado.explicacaoFeedback().contains("Linha 2"));
        assertTrue(resultado.passosResolucao().stream().anyMatch(p -> p.contains("Divergências encontradas")));
    }

    @Test
    @DisplayName("Tabela-verdade: deve rejeitar quantidade incorreta de linhas")
    void deveRejeitarTabelaVerdadeTamanhoInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> avaliador.avaliar(exercicioTabelaVerdade(), null, List.of(true, false))
        );
    }

    @Test
    @DisplayName("Equivalência: deve aprovar fórmula semanticamente equivalente (De Morgan)")
    void deveAprovarEquivalenciaCorreta() {
        ResultadoAvaliacao resultado = avaliador.avaliar(exercicioEquivalencia(), "~P v ~Q", null);

        assertTrue(resultado.correto());
        assertEquals(20, resultado.pontuacaoObtida());
        assertTrue(resultado.explicacaoFeedback().contains("equivalente correta"));
    }

    @Test
    @DisplayName("Equivalência: deve reprovar fórmula não equivalente exibindo contraexemplo")
    void deveReprovarEquivalenciaIncorretaComContraexemplo() {
        ResultadoAvaliacao resultado = avaliador.avaliar(exercicioEquivalencia(), "~P ^ ~Q", null);

        assertFalse(resultado.correto());
        assertEquals(0, resultado.pontuacaoObtida());
        assertTrue(resultado.explicacaoFeedback().contains("Contraexemplo"));
        assertTrue(resultado.passosResolucao().stream().anyMatch(p -> p.contains("Contraexemplo encontrado")));
    }

    @Test
    @DisplayName("Equivalência: deve rejeitar fórmula sintaticamente malformada")
    void deveRejeitarFormulaMalformada() {
        assertThrows(
                IllegalArgumentException.class,
                () -> avaliador.avaliar(exercicioEquivalencia(), "P ^^ Q", null)
        );
    }
}
