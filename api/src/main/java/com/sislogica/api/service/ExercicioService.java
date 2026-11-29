package com.sislogica.api.service;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.TipoExercicio;
import com.sislogica.api.domain.repository.ExercicioRepositoryPort;
import com.sislogica.api.dto.ExercicioRequestDTO;
import com.sislogica.api.dto.ExercicioResponseDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ExercicioService {

    @Inject
    public ExercicioRepositoryPort exercicioRepository;

    public ExercicioService() {
    }

    public ExercicioService(ExercicioRepositoryPort exercicioRepository) {
        this.exercicioRepository = exercicioRepository;
    }

    @Transactional
    public ExercicioResponseDTO criar(ExercicioRequestDTO dto) {
        int pontuacaoMaxima = dto.pontuacaoMaxima() != null ? dto.pontuacaoMaxima() : 10;
        Exercicio domain = new Exercicio(
                null,
                dto.titulo(),
                dto.enunciado(),
                dto.tipo(),
                dto.alternativas(),
                dto.gabarito(),
                dto.explicacao(),
                pontuacaoMaxima,
                Instant.now()
        );

        Exercicio salvo = exercicioRepository.salvar(domain);
        return ExercicioResponseDTO.fromDomain(salvo);
    }

    public Optional<ExercicioResponseDTO> buscarPorId(Long id) {
        return exercicioRepository.buscarPorId(id)
                .map(ExercicioResponseDTO::fromDomain);
    }

    public List<ExercicioResponseDTO> listarPaginado(int pagina, int tamanho, TipoExercicio tipo) {
        return exercicioRepository.listar(pagina, tamanho, tipo)
                .stream()
                .map(ExercicioResponseDTO::fromDomain)
                .toList();
    }

    @Transactional
    public boolean deletar(Long id) {
        return exercicioRepository.deletarPorId(id);
    }
}
