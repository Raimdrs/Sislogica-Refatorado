package com.sislogica.api.domain.model;

import java.time.Instant;
import java.util.List;

/**
 * Entidade pura de domínio representando o registro histórico de uma tentativa de submissão de exercício.
 */
public class SubmissaoExercicio {

    private final Long id;
    private final Long exercicioId;
    private final String alunoIdentificador;
    private final String respostaSubmetida;
    private final boolean correto;
    private final int pontuacaoObtida;
    private final String explicacaoFeedback;
    private final List<String> passosResolucao;
    private final Instant submetidoEm;

    public SubmissaoExercicio(
            Long id,
            Long exercicioId,
            String alunoIdentificador,
            String respostaSubmetida,
            boolean correto,
            int pontuacaoObtida,
            String explicacaoFeedback,
            List<String> passosResolucao,
            Instant submetidoEm
    ) {
        if (exercicioId == null || exercicioId <= 0) {
            throw new IllegalArgumentException("O ID do exercício é obrigatório.");
        }
        if (alunoIdentificador == null || alunoIdentificador.isBlank()) {
            throw new IllegalArgumentException("O identificador do aluno é obrigatório.");
        }
        if (respostaSubmetida == null || respostaSubmetida.isBlank()) {
            throw new IllegalArgumentException("A resposta submetida é obrigatória.");
        }
        if (pontuacaoObtida < 0) {
            throw new IllegalArgumentException("A pontuação obtida não pode ser negativa.");
        }
        if (explicacaoFeedback == null || explicacaoFeedback.isBlank()) {
            throw new IllegalArgumentException("A explicação do feedback é obrigatória.");
        }

        this.id = id;
        this.exercicioId = exercicioId;
        this.alunoIdentificador = alunoIdentificador.trim();
        this.respostaSubmetida = respostaSubmetida.trim();
        this.correto = correto;
        this.pontuacaoObtida = pontuacaoObtida;
        this.explicacaoFeedback = explicacaoFeedback.trim();
        this.passosResolucao = passosResolucao == null ? List.of() : List.copyOf(passosResolucao);
        this.submetidoEm = submetidoEm != null ? submetidoEm : Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getExercicioId() {
        return exercicioId;
    }

    public String getAlunoIdentificador() {
        return alunoIdentificador;
    }

    public String getRespostaSubmetida() {
        return respostaSubmetida;
    }

    public boolean isCorreto() {
        return correto;
    }

    public int getPontuacaoObtida() {
        return pontuacaoObtida;
    }

    public String getExplicacaoFeedback() {
        return explicacaoFeedback;
    }

    public List<String> getPassosResolucao() {
        return passosResolucao;
    }

    public Instant getSubmetidoEm() {
        return submetidoEm;
    }
}
