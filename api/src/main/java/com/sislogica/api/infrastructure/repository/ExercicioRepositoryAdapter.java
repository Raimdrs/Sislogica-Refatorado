package com.sislogica.api.infrastructure.repository;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.TipoExercicio;
import com.sislogica.api.domain.repository.ExercicioRepositoryPort;
import com.sislogica.api.infrastructure.entity.ExercicioPanacheEntity;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ExercicioRepositoryAdapter implements ExercicioRepositoryPort {

    @Override
    public Exercicio salvar(Exercicio exercicio) {
        ExercicioPanacheEntity entity;
        if (exercicio.getId() != null) {
            entity = ExercicioPanacheEntity.findById(exercicio.getId());
            if (entity == null) {
                throw new IllegalArgumentException(
                        "Exercício com ID " + exercicio.getId() + " não encontrado para atualização."
                );
            }
        } else {
            entity = new ExercicioPanacheEntity();
        }

        entity.titulo = exercicio.getTitulo();
        entity.enunciado = exercicio.getEnunciado();
        entity.tipo = exercicio.getTipo();
        entity.alternativas = exercicio.getAlternativas().isEmpty()
                ? null
                : new ArrayList<>(exercicio.getAlternativas());
        entity.gabarito = exercicio.getGabarito();
        entity.explicacao = exercicio.getExplicacao();
        entity.pontuacaoMaxima = exercicio.getPontuacaoMaxima();

        entity.persist();
        return toDomain(entity);
    }

    @Override
    public Optional<Exercicio> buscarPorId(Long id) {
        return ExercicioPanacheEntity.<ExercicioPanacheEntity>findByIdOptional(id)
                .map(this::toDomain);
    }

    @Override
    public List<Exercicio> listar(int pagina, int tamanho, TipoExercicio tipo) {
        if (tipo != null) {
            return ExercicioPanacheEntity.<ExercicioPanacheEntity>find("tipo = ?1 ORDER BY id ASC", tipo)
                    .page(Page.of(pagina, tamanho))
                    .list()
                    .stream()
                    .map(this::toDomain)
                    .toList();
        }

        return ExercicioPanacheEntity.<ExercicioPanacheEntity>find("ORDER BY id ASC")
                .page(Page.of(pagina, tamanho))
                .list()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean deletarPorId(Long id) {
        return ExercicioPanacheEntity.deleteById(id);
    }

    private Exercicio toDomain(ExercicioPanacheEntity entity) {
        return new Exercicio(
                entity.id,
                entity.titulo,
                entity.enunciado,
                entity.tipo,
                entity.alternativas == null ? List.of() : entity.alternativas,
                entity.gabarito,
                entity.explicacao,
                entity.pontuacaoMaxima,
                entity.criadoEm
        );
    }
}
