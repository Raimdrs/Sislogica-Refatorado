package com.sislogica.api.service;

import com.sislogica.api.domain.logic.SilogismoAnalisePort;
import com.sislogica.api.domain.model.Proposicao;
import com.sislogica.api.domain.model.Silogismo;
import com.sislogica.api.domain.model.SilogismoDetalhe;
import com.sislogica.api.domain.repository.SilogismoRepositoryPort;
import com.sislogica.api.domain.repository.TurmaRepositoryPort;
import com.sislogica.api.dto.SilogismoRequestDTO;
import com.sislogica.api.dto.SilogismoResponseDTO;
import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheKey;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class SilogismoService {

    @Inject
    public SilogismoRepositoryPort silogismoRepository;

    @Inject
    public TurmaRepositoryPort turmaRepository;

    @Inject
    public SilogismoAnalisePort silogismoAnalisePort;

    public SilogismoService() {
    }

    public SilogismoService(SilogismoRepositoryPort silogismoRepository) {
        this.silogismoRepository = silogismoRepository;
    }

    public SilogismoService(SilogismoRepositoryPort silogismoRepository, TurmaRepositoryPort turmaRepository) {
        this(silogismoRepository, turmaRepository, null);
    }

    public SilogismoService(SilogismoRepositoryPort silogismoRepository, TurmaRepositoryPort turmaRepository, SilogismoAnalisePort silogismoAnalisePort) {
        this.silogismoRepository = silogismoRepository;
        this.turmaRepository = turmaRepository;
        this.silogismoAnalisePort = silogismoAnalisePort;
    }

    @Transactional
    public SilogismoResponseDTO criar(SilogismoRequestDTO dto) {
        validarTurmaExistente(dto.turmaId);

        Proposicao maior = dto.premissaMaior != null ? dto.premissaMaior.toDomain() : null;
        Proposicao menor = dto.premissaMenor != null ? dto.premissaMenor.toDomain() : null;
        Proposicao conclusao = dto.conclusao != null ? dto.conclusao.toDomain() : null;

        SilogismoDetalhe detalhe = null;
        if (silogismoAnalisePort != null && maior != null && menor != null && conclusao != null) {
            detalhe = silogismoAnalisePort.analisar(maior, menor, conclusao);
        }

        Silogismo domain = new Silogismo(
                null,
                dto.titulo,
                maior,
                menor,
                conclusao,
                dto.turmaId,
                detalhe,
                Instant.now()
        );
        Silogismo salvo = silogismoRepository.salvar(domain);
        return SilogismoResponseDTO.fromDomain(salvo);
    }

    @CacheResult(cacheName = "silogismos")
    public Optional<SilogismoResponseDTO> buscarPorId(@CacheKey Long id) {
        return silogismoRepository.buscarPorId(id)
                .map(SilogismoResponseDTO::fromDomain);
    }

    public List<SilogismoResponseDTO> listarPaginado(int pagina, int tamanho, String modo) {
        return silogismoRepository.listar(pagina, tamanho, modo)
                .stream()
                .map(SilogismoResponseDTO::fromDomain)
                .toList();
    }

    @Transactional
    @CacheInvalidate(cacheName = "silogismos")
    public Optional<SilogismoResponseDTO> atualizar(@CacheKey Long id, SilogismoRequestDTO dto) {
        Optional<Silogismo> existente = silogismoRepository.buscarPorId(id);
        if (existente.isEmpty()) {
            return Optional.empty();
        }

        validarTurmaExistente(dto.turmaId);

        Proposicao maior = dto.premissaMaior != null ? dto.premissaMaior.toDomain() : null;
        Proposicao menor = dto.premissaMenor != null ? dto.premissaMenor.toDomain() : null;
        Proposicao conclusao = dto.conclusao != null ? dto.conclusao.toDomain() : null;

        SilogismoDetalhe detalhe = null;
        if (silogismoAnalisePort != null && maior != null && menor != null && conclusao != null) {
            detalhe = silogismoAnalisePort.analisar(maior, menor, conclusao);
        }

        Silogismo domain = existente.get();
        domain.setTitulo(dto.titulo);
        domain.setPremissaMaior(maior);
        domain.setPremissaMenor(menor);
        domain.setConclusao(conclusao);
        domain.setTurmaId(dto.turmaId);
        if (detalhe != null) {
            domain.setDetalhe(detalhe);
        }

        Silogismo atualizado = silogismoRepository.salvar(domain);
        return Optional.of(SilogismoResponseDTO.fromDomain(atualizado));
    }

    private void validarTurmaExistente(Long turmaId) {
        if (turmaRepository != null && (turmaId == null || turmaRepository.buscarPorId(turmaId).isEmpty())) {
            throw new IllegalArgumentException("Turma com ID " + turmaId + " não encontrada.");
        }
    }

    @Transactional
    @CacheInvalidate(cacheName = "silogismos")
    public boolean deletar(@CacheKey Long id) {
        return silogismoRepository.deletarPorId(id);
    }

    public List<SilogismoResponseDTO> buscarPorTurmaPaginado(Long turmaId, int pagina, int tamanho) {
        return silogismoRepository.listarPorTurma(turmaId, pagina, tamanho)
                .stream()
                .map(SilogismoResponseDTO::fromDomain)
                .toList();
    }
}
