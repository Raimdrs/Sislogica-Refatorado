package com.sislogica.api.infrastructure.repository;

import com.sislogica.api.domain.model.SubmissaoExercicio;
import com.sislogica.api.domain.repository.SubmissaoExercicioRepositoryPort;
import com.sislogica.api.infrastructure.entity.ExercicioPanacheEntity;
import com.sislogica.api.infrastructure.entity.SubmissaoExercicioPanacheEntity;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class SubmissaoExercicioRepositoryAdapter implements SubmissaoExercicioRepositoryPort {

    @Override
    public SubmissaoExercicio salvar(SubmissaoExercicio submissao) {
        ExercicioPanacheEntity exercicioEntity = ExercicioPanacheEntity.findById(submissao.getExercicioId());
        if (exercicioEntity == null) {
            throw new IllegalArgumentException(
                    "Exercício com ID " + submissao.getExercicioId() + " não encontrado para registrar submissão."
            );
        }

        SubmissaoExercicioPanacheEntity entity = new SubmissaoExercicioPanacheEntity();
        entity.exercicio = exercicioEntity;
        entity.alunoIdentificador = submissao.getAlunoIdentificador();
        entity.respostaSubmetida = submissao.getRespostaSubmetida();
        entity.correto = submissao.isCorreto();
        entity.pontuacaoObtida = submissao.getPontuacaoObtida();
        entity.explicacaoFeedback = submissao.getExplicacaoFeedback();
        entity.passosResolucao = submissao.getPassosResolucao().isEmpty()
                ? null
                : new ArrayList<>(submissao.getPassosResolucao());

        entity.persist();
        return toDomain(entity);
    }

    @Override
    public Optional<SubmissaoExercicio> buscarPorId(Long id) {
        return SubmissaoExercicioPanacheEntity.<SubmissaoExercicioPanacheEntity>findByIdOptional(id)
                .map(this::toDomain);
    }

    @Override
    public List<SubmissaoExercicio> listarPorExercicio(
            Long exercicioId,
            String alunoIdentificador,
            int pagina,
            int tamanho
    ) {
        if (alunoIdentificador != null && !alunoIdentificador.isBlank()) {
            return SubmissaoExercicioPanacheEntity.<SubmissaoExercicioPanacheEntity>find(
                            "exercicio.id = ?1 AND LOWER(alunoIdentificador) = LOWER(?2) ORDER BY submetidoEm DESC, id DESC",
                            exercicioId,
                            alunoIdentificador.trim()
                    )
                    .page(Page.of(pagina, tamanho))
                    .list()
                    .stream()
                    .map(this::toDomain)
                    .toList();
        }

        return SubmissaoExercicioPanacheEntity.<SubmissaoExercicioPanacheEntity>find(
                        "exercicio.id = ?1 ORDER BY submetidoEm DESC, id DESC",
                        exercicioId
                )
                .page(Page.of(pagina, tamanho))
                .list()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private SubmissaoExercicio toDomain(SubmissaoExercicioPanacheEntity entity) {
        return new SubmissaoExercicio(
                entity.id,
                entity.exercicio.id,
                entity.alunoIdentificador,
                entity.respostaSubmetida,
                entity.correto,
                entity.pontuacaoObtida,
                entity.explicacaoFeedback,
                entity.passosResolucao == null ? List.of() : entity.passosResolucao,
                entity.submetidoEm
        );
    }
}
