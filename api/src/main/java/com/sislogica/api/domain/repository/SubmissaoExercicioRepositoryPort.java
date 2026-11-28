package com.sislogica.api.domain.repository;

import com.sislogica.api.domain.model.SubmissaoExercicio;

import java.util.List;
import java.util.Optional;

/**
 * Porta de saída (Output Port) para persistência do histórico de submissões de exercícios.
 */
public interface SubmissaoExercicioRepositoryPort {

    SubmissaoExercicio salvar(SubmissaoExercicio submissao);

    Optional<SubmissaoExercicio> buscarPorId(Long id);

    List<SubmissaoExercicio> listarPorExercicio(Long exercicioId, String alunoIdentificador, int pagina, int tamanho);
}
