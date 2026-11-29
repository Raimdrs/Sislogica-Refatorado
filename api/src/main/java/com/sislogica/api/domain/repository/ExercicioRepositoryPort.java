package com.sislogica.api.domain.repository;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.TipoExercicio;

import java.util.List;
import java.util.Optional;

/**
 * Porta de saída (Output Port) para persistência de Exercícios.
 */
public interface ExercicioRepositoryPort {

    Exercicio salvar(Exercicio exercicio);

    Optional<Exercicio> buscarPorId(Long id);

    List<Exercicio> listar(int pagina, int tamanho, TipoExercicio tipo);

    boolean deletarPorId(Long id);
}
