package com.sislogica.api.domain.model;

import com.sislogica.api.domain.logic.ParserProposicional;

import java.time.Instant;
import java.util.List;

/**
 * Entidade pura de domínio representando um exercício prático de lógica formal.
 */
public class Exercicio {

    private static final ParserProposicional PARSER = new ParserProposicional();

    private Long id;
    private String titulo;
    private String enunciado;
    private TipoExercicio tipo;
    private List<String> alternativas;
    private String gabarito;
    private String explicacao;
    private int pontuacaoMaxima;
    private Instant criadoEm;

    public Exercicio(
            Long id,
            String titulo,
            String enunciado,
            TipoExercicio tipo,
            List<String> alternativas,
            String gabarito,
            String explicacao,
            int pontuacaoMaxima,
            Instant criadoEm
    ) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título do exercício é obrigatório.");
        }
        if (enunciado == null || enunciado.isBlank()) {
            throw new IllegalArgumentException("O enunciado do exercício é obrigatório.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo do exercício é obrigatório.");
        }
        if (gabarito == null || gabarito.isBlank()) {
            throw new IllegalArgumentException("O gabarito formal do exercício é obrigatório.");
        }
        if (explicacao == null || explicacao.isBlank()) {
            throw new IllegalArgumentException("A explicação da resolução é obrigatória.");
        }
        if (pontuacaoMaxima <= 0) {
            throw new IllegalArgumentException("A pontuação máxima deve ser maior que zero.");
        }

        List<String> alternativasNormalizadas = alternativas == null
                ? List.of()
                : alternativas.stream()
                        .filter(a -> a != null && !a.isBlank())
                        .map(String::trim)
                        .toList();

        if (tipo == TipoExercicio.MULTIPLA_ESCOLHA && alternativasNormalizadas.size() < 2) {
            throw new IllegalArgumentException(
                    "Exercícios de múltipla escolha devem possuir pelo menos duas alternativas."
            );
        }

        if (tipo == TipoExercicio.TABELA_VERDADE || tipo == TipoExercicio.EQUIVALENCIA) {
            PARSER.parse(gabarito.trim());
        }

        this.id = id;
        this.titulo = titulo.trim();
        this.enunciado = enunciado.trim();
        this.tipo = tipo;
        this.alternativas = alternativasNormalizadas;
        this.gabarito = gabarito.trim();
        this.explicacao = explicacao.trim();
        this.pontuacaoMaxima = pontuacaoMaxima;
        this.criadoEm = criadoEm != null ? criadoEm : Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public TipoExercicio getTipo() {
        return tipo;
    }

    public List<String> getAlternativas() {
        return alternativas;
    }

    public String getGabarito() {
        return gabarito;
    }

    public String getExplicacao() {
        return explicacao;
    }

    public int getPontuacaoMaxima() {
        return pontuacaoMaxima;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
