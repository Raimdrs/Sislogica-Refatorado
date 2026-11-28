package com.sislogica.api.service;

import com.sislogica.api.domain.logic.AvaliadorSubmissaoDomainService;
import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.ResultadoAvaliacao;
import com.sislogica.api.domain.model.SubmissaoExercicio;
import com.sislogica.api.domain.repository.ExercicioRepositoryPort;
import com.sislogica.api.domain.repository.SubmissaoExercicioRepositoryPort;
import com.sislogica.api.dto.ResultadoCorrecaoDTO;
import com.sislogica.api.dto.SubmissaoRequestDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CorrecaoService {

    @Inject
    public ExercicioRepositoryPort exercicioRepository;

    @Inject
    public SubmissaoExercicioRepositoryPort submissaoRepository;

    private final AvaliadorSubmissaoDomainService avaliador;

    public CorrecaoService() {
        this.avaliador = new AvaliadorSubmissaoDomainService();
    }

    public CorrecaoService(
            ExercicioRepositoryPort exercicioRepository,
            SubmissaoExercicioRepositoryPort submissaoRepository,
            AvaliadorSubmissaoDomainService avaliador
    ) {
        this.exercicioRepository = exercicioRepository;
        this.submissaoRepository = submissaoRepository;
        this.avaliador = avaliador;
    }

    @Transactional
    public Optional<ResultadoCorrecaoDTO> submeterECorrigir(Long exercicioId, SubmissaoRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Os dados da submissão são obrigatórios.");
        }

        Optional<Exercicio> exercicioOpt = exercicioRepository.buscarPorId(exercicioId);
        if (exercicioOpt.isEmpty()) {
            return Optional.empty();
        }

        Exercicio exercicio = exercicioOpt.get();
        ResultadoAvaliacao avaliacao = avaliador.avaliar(exercicio, dto.resposta(), dto.tabelaVerdade());

        SubmissaoExercicio novaSubmissao = new SubmissaoExercicio(
                null,
                exercicio.getId(),
                dto.alunoIdentificador(),
                avaliacao.respostaNormalizada(),
                avaliacao.correto(),
                avaliacao.pontuacaoObtida(),
                avaliacao.explicacaoFeedback(),
                avaliacao.passosResolucao(),
                Instant.now()
        );

        SubmissaoExercicio salva = submissaoRepository.salvar(novaSubmissao);
        return Optional.of(ResultadoCorrecaoDTO.fromDomain(exercicio, salva));
    }

    public Optional<List<ResultadoCorrecaoDTO>> listarHistorico(
            Long exercicioId,
            String alunoIdentificador,
            int pagina,
            int tamanho
    ) {
        Optional<Exercicio> exercicioOpt = exercicioRepository.buscarPorId(exercicioId);
        if (exercicioOpt.isEmpty()) {
            return Optional.empty();
        }

        Exercicio exercicio = exercicioOpt.get();
        List<ResultadoCorrecaoDTO> historico = submissaoRepository
                .listarPorExercicio(exercicioId, alunoIdentificador, pagina, tamanho)
                .stream()
                .map(submissao -> ResultadoCorrecaoDTO.fromDomain(exercicio, submissao))
                .toList();

        return Optional.of(historico);
    }

    public Optional<ResultadoCorrecaoDTO> buscarSubmissaoPorId(Long exercicioId, Long submissaoId) {
        Optional<Exercicio> exercicioOpt = exercicioRepository.buscarPorId(exercicioId);
        if (exercicioOpt.isEmpty()) {
            return Optional.empty();
        }

        Exercicio exercicio = exercicioOpt.get();
        return submissaoRepository.buscarPorId(submissaoId)
                .filter(submissao -> submissao.getExercicioId().equals(exercicioId))
                .map(submissao -> ResultadoCorrecaoDTO.fromDomain(exercicio, submissao));
    }
}
