package com.sislogica.api.service;

import com.sislogica.api.domain.logic.AvaliadorSubmissaoDomainService;
import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.SubmissaoExercicio;
import com.sislogica.api.domain.model.TipoExercicio;
import com.sislogica.api.domain.repository.ExercicioRepositoryPort;
import com.sislogica.api.domain.repository.SubmissaoExercicioRepositoryPort;
import com.sislogica.api.dto.ResultadoCorrecaoDTO;
import com.sislogica.api.dto.SubmissaoRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorrecaoServiceTest {

    private static class InMemoryExercicioRepository implements ExercicioRepositoryPort {
        private final Map<Long, Exercicio> storage = new HashMap<>();
        private final AtomicLong seq = new AtomicLong(1);

        @Override
        public Exercicio salvar(Exercicio exercicio) {
            Long id = exercicio.getId() != null ? exercicio.getId() : seq.getAndIncrement();
            Exercicio salvo = new Exercicio(
                    id,
                    exercicio.getTitulo(),
                    exercicio.getEnunciado(),
                    exercicio.getTipo(),
                    exercicio.getAlternativas(),
                    exercicio.getGabarito(),
                    exercicio.getExplicacao(),
                    exercicio.getPontuacaoMaxima(),
                    exercicio.getCriadoEm()
            );
            storage.put(id, salvo);
            return salvo;
        }

        @Override
        public Optional<Exercicio> buscarPorId(Long id) {
            return Optional.ofNullable(storage.get(id));
        }

        @Override
        public List<Exercicio> listar(int pagina, int tamanho, TipoExercicio tipo) {
            return storage.values().stream()
                    .filter(e -> tipo == null || e.getTipo() == tipo)
                    .sorted(Comparator.comparing(Exercicio::getId))
                    .skip((long) pagina * tamanho)
                    .limit(tamanho)
                    .toList();
        }

        @Override
        public boolean deletarPorId(Long id) {
            return storage.remove(id) != null;
        }
    }

    private static class InMemorySubmissaoRepository implements SubmissaoExercicioRepositoryPort {
        private final List<SubmissaoExercicio> storage = new ArrayList<>();
        private final AtomicLong seq = new AtomicLong(1);

        @Override
        public SubmissaoExercicio salvar(SubmissaoExercicio submissao) {
            Long id = seq.getAndIncrement();
            SubmissaoExercicio salva = new SubmissaoExercicio(
                    id,
                    submissao.getExercicioId(),
                    submissao.getAlunoIdentificador(),
                    submissao.getRespostaSubmetida(),
                    submissao.isCorreto(),
                    submissao.getPontuacaoObtida(),
                    submissao.getExplicacaoFeedback(),
                    submissao.getPassosResolucao(),
                    submissao.getSubmetidoEm()
            );
            storage.add(salva);
            return salva;
        }

        @Override
        public Optional<SubmissaoExercicio> buscarPorId(Long id) {
            return storage.stream().filter(s -> s.getId().equals(id)).findFirst();
        }

        @Override
        public List<SubmissaoExercicio> listarPorExercicio(Long exercicioId, String alunoIdentificador, int pagina, int tamanho) {
            return storage.stream()
                    .filter(s -> s.getExercicioId().equals(exercicioId))
                    .filter(s -> alunoIdentificador == null || alunoIdentificador.isBlank()
                            || s.getAlunoIdentificador().equalsIgnoreCase(alunoIdentificador.trim()))
                    .sorted(Comparator.comparing(SubmissaoExercicio::getId).reversed())
                    .skip((long) pagina * tamanho)
                    .limit(tamanho)
                    .toList();
        }
    }

    @Test
    @DisplayName("Deve corrigir, registrar histórico de tentativas e filtrar por aluno")
    void deveCorrigirERegistrarHistorico() {
        InMemoryExercicioRepository exercicioRepo = new InMemoryExercicioRepository();
        InMemorySubmissaoRepository submissaoRepo = new InMemorySubmissaoRepository();
        CorrecaoService service = new CorrecaoService(exercicioRepo, submissaoRepo, new AvaliadorSubmissaoDomainService());

        Exercicio exercicio = exercicioRepo.salvar(new Exercicio(
                null,
                "Implicação Material",
                "Escreva uma fórmula equivalente a P -> Q.",
                TipoExercicio.EQUIVALENCIA,
                List.of(),
                "P -> Q",
                "Pela equivalência da implicação material, P -> Q equivale a ~P v Q.",
                10,
                Instant.now()
        ));

        ResultadoCorrecaoDTO tentativaErrada = service.submeterECorrigir(
                exercicio.getId(),
                new SubmissaoRequestDTO("aluno-01", "P ^ Q", null)
        ).orElseThrow();

        assertFalse(tentativaErrada.correto());
        assertEquals(0, tentativaErrada.pontuacaoObtida());
        assertNotNull(tentativaErrada.submissaoId());

        ResultadoCorrecaoDTO tentativaCerta = service.submeterECorrigir(
                exercicio.getId(),
                new SubmissaoRequestDTO("aluno-01", "~P v Q", null)
        ).orElseThrow();

        assertTrue(tentativaCerta.correto());
        assertEquals(10, tentativaCerta.pontuacaoObtida());

        service.submeterECorrigir(
                exercicio.getId(),
                new SubmissaoRequestDTO("aluno-02", "~P v Q", null)
        );

        List<ResultadoCorrecaoDTO> historicoGeral = service.listarHistorico(exercicio.getId(), null, 0, 10).orElseThrow();
        assertEquals(3, historicoGeral.size());

        List<ResultadoCorrecaoDTO> historicoAluno1 = service.listarHistorico(exercicio.getId(), "aluno-01", 0, 10).orElseThrow();
        assertEquals(2, historicoAluno1.size());
    }

    @Test
    @DisplayName("Deve retornar Optional.empty quando o exercício não existir")
    void deveRetornarVazioParaExercicioInexistente() {
        CorrecaoService service = new CorrecaoService(
                new InMemoryExercicioRepository(),
                new InMemorySubmissaoRepository(),
                new AvaliadorSubmissaoDomainService()
        );

        Optional<ResultadoCorrecaoDTO> resultado = service.submeterECorrigir(
                999L,
                new SubmissaoRequestDTO("aluno-01", "A", null)
        );

        assertTrue(resultado.isEmpty());
    }
}
