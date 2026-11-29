package com.sislogica.api.dto;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.SubmissaoExercicio;
import com.sislogica.api.domain.model.TipoExercicio;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Feedback imediato da correção automática de uma submissão de exercício")
public record ResultadoCorrecaoDTO(
        Long submissaoId,
        Long exercicioId,
        String tituloExercicio,
        TipoExercicio tipoExercicio,
        String alunoIdentificador,
        String respostaSubmetida,
        boolean correto,
        int pontuacaoObtida,
        int pontuacaoMaxima,
        String explicacao,
        List<String> passosResolucao,
        Instant submetidoEm
) {
    public static ResultadoCorrecaoDTO fromDomain(Exercicio exercicio, SubmissaoExercicio submissao) {
        return new ResultadoCorrecaoDTO(
                submissao.getId(),
                exercicio.getId(),
                exercicio.getTitulo(),
                exercicio.getTipo(),
                submissao.getAlunoIdentificador(),
                submissao.getRespostaSubmetida(),
                submissao.isCorreto(),
                submissao.getPontuacaoObtida(),
                exercicio.getPontuacaoMaxima(),
                submissao.getExplicacaoFeedback(),
                submissao.getPassosResolucao(),
                submissao.getSubmetidoEm()
        );
    }
}
