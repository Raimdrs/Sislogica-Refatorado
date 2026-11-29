package com.sislogica.api.service;

import com.sislogica.api.domain.model.Proposicao;
import com.sislogica.api.domain.model.Quantificador;
import com.sislogica.api.domain.model.Silogismo;
import com.sislogica.api.domain.model.SilogismoDetalhe;
import com.sislogica.api.domain.model.Termo;
import com.sislogica.api.domain.model.Turma;
import com.sislogica.api.domain.repository.SilogismoRepositoryPort;
import com.sislogica.api.domain.repository.TurmaRepositoryPort;
import com.sislogica.api.dto.ProposicaoDTO;
import com.sislogica.api.dto.SilogismoDetalheDTO;
import com.sislogica.api.dto.SilogismoRequestDTO;
import com.sislogica.api.dto.SilogismoResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SilogismoServiceTest {

    private SilogismoService service;
    private Silogismo domainModel;
    private ProposicaoDTO premissaMaiorDTO;
    private ProposicaoDTO premissaMenorDTO;
    private ProposicaoDTO conclusaoDTO;
    private SilogismoDetalheDTO detalheDTO;

    @BeforeEach
    void setUp() {
        premissaMaiorDTO = new ProposicaoDTO(Quantificador.A, Termo.M, Termo.T, "Todo M é T");
        premissaMenorDTO = new ProposicaoDTO(Quantificador.A, Termo.t, Termo.M, "Todo t é M");
        conclusaoDTO = new ProposicaoDTO(Quantificador.A, Termo.t, Termo.T, "Todo t é T");
        detalheDTO = new SilogismoDetalheDTO("AAA-1", "Barbara", true, false, null);

        domainModel = new Silogismo(
                1L,
                "Barbara Teste",
                new Proposicao(1L, Quantificador.A, Termo.M, Termo.T, "Todo M é T"),
                new Proposicao(2L, Quantificador.A, Termo.t, Termo.M, "Todo t é M"),
                new Proposicao(3L, Quantificador.A, Termo.t, Termo.T, "Todo t é T"),
                1L,
                new SilogismoDetalhe(1L, "AAA-1", "Barbara", true, false, null),
                Instant.now()
        );
    }

    @Test
    @DisplayName("Deve criar silogismo com sucesso")
    void deveCriarSilogismoComSucesso() {
        SilogismoRepositoryPort fakeRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                s.setId(10L);
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) {
                return List.of();
            }

            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) {
                return List.of();
            }

            @Override
            public boolean deletarPorId(Long id) {
                return false;
            }
        };

        service = new SilogismoService(fakeRepo);

        SilogismoRequestDTO requestDTO = new SilogismoRequestDTO(
                "Barbara Teste",
                premissaMaiorDTO,
                premissaMenorDTO,
                conclusaoDTO,
                1L
        );

        SilogismoResponseDTO responseDTO = service.criar(requestDTO);

        assertNotNull(responseDTO);
        assertEquals(10L, responseDTO.id);
        assertEquals("Barbara Teste", responseDTO.titulo);
        assertEquals(premissaMaiorDTO, responseDTO.premissaMaior);
        assertNull(responseDTO.detalhe);
    }

    @Test
    @DisplayName("Deve buscar silogismo por id existente retornando detalhe vinculado")
    void deveBuscarSilogismoPorIdExistente() {
        SilogismoRepositoryPort fakeRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) {
                return Optional.of(domainModel);
            }

            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) {
                return List.of();
            }

            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) {
                return List.of();
            }

            @Override
            public boolean deletarPorId(Long id) {
                return false;
            }
        };

        service = new SilogismoService(fakeRepo);

        Optional<SilogismoResponseDTO> opt = service.buscarPorId(1L);

        assertTrue(opt.isPresent());
        assertEquals("Barbara Teste", opt.get().titulo);
        assertNotNull(opt.get().detalhe);
        assertEquals("AAA-1", opt.get().detalhe.modo());
    }

    @Test
    @DisplayName("Deve listar silogismos paginados")
    void deveListarSilogismosPaginados() {
        SilogismoRepositoryPort fakeRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) {
                return List.of();
            }

            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) {
                return List.of(domainModel);
            }

            @Override
            public boolean deletarPorId(Long id) {
                return false;
            }
        };

        service = new SilogismoService(fakeRepo);

        List<SilogismoResponseDTO> lista = service.listarPaginado(0, 10, "AAA-1");

        assertEquals(1, lista.size());
        assertEquals("AAA-1", lista.getFirst().detalhe.modo());
    }

    @Test
    @DisplayName("Deve atualizar silogismo existente com sucesso")
    void deveAtualizarSilogismoComSucesso() {
        SilogismoRepositoryPort fakeRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) {
                return Optional.of(domainModel);
            }

            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) {
                return List.of();
            }

            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) {
                return List.of();
            }

            @Override
            public boolean deletarPorId(Long id) {
                return false;
            }
        };

        service = new SilogismoService(fakeRepo);

        SilogismoRequestDTO dto = new SilogismoRequestDTO(
                "Barbara Atualizado",
                premissaMaiorDTO,
                premissaMenorDTO,
                conclusaoDTO,
                1L
        );

        Optional<SilogismoResponseDTO> atualizado = service.atualizar(1L, dto);

        assertTrue(atualizado.isPresent());
        assertEquals("Barbara Atualizado", atualizado.get().titulo);
    }

    @Test
    @DisplayName("Deve retornar vazio ao atualizar silogismo inexistente")
    void deveRetornarVazioAoAtualizarInexistente() {
        SilogismoRepositoryPort fakeRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) {
                return List.of();
            }

            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) {
                return List.of();
            }

            @Override
            public boolean deletarPorId(Long id) {
                return false;
            }
        };

        service = new SilogismoService(fakeRepo);

        SilogismoRequestDTO dto = new SilogismoRequestDTO(
                "Barbara Atualizado",
                premissaMaiorDTO,
                premissaMenorDTO,
                conclusaoDTO,
                1L
        );

        Optional<SilogismoResponseDTO> atualizado = service.atualizar(999L, dto);

        assertTrue(atualizado.isEmpty());
    }

    @Test
    @DisplayName("Deve deletar silogismo por id")
    void deveDeletarSilogismoPorId() {
        SilogismoRepositoryPort fakeRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) {
                return List.of();
            }

            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) {
                return List.of();
            }

            @Override
            public boolean deletarPorId(Long id) {
                return id.equals(1L);
            }
        };

        service = new SilogismoService(fakeRepo);

        assertTrue(service.deletar(1L));
        assertFalse(service.deletar(999L));
    }

    @Test
    @DisplayName("Deve buscar silogismos por turma paginado via repositório")
    void deveBuscarSilogismosPorTurmaPaginado() {
        SilogismoRepositoryPort fakeRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) {
                return List.of(domainModel);
            }

            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) {
                return List.of();
            }

            @Override
            public boolean deletarPorId(Long id) {
                return false;
            }
        };

        service = new SilogismoService(fakeRepo);

        List<SilogismoResponseDTO> lista = service.buscarPorTurmaPaginado(1L, 0, 10);

        assertEquals(1, lista.size());
        assertEquals("Barbara Teste", lista.getFirst().titulo);
    }

    @Test
    @DisplayName("Deve lançar IllegalArgumentException ao criar silogismo com turma inexistente")
    void deveLancarExcecaoAoCriarSilogismoComTurmaInexistente() {
        SilogismoRepositoryPort fakeSilogismoRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) {
                return List.of();
            }

            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) {
                return List.of();
            }

            @Override
            public boolean deletarPorId(Long id) {
                return false;
            }
        };

        TurmaRepositoryPort fakeTurmaRepo = new TurmaRepositoryPort() {
            @Override
            public Turma salvar(Turma turma) {
                return turma;
            }

            @Override
            public Optional<Turma> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public Optional<Turma> buscarPorCodigo(String codigo) {
                return Optional.empty();
            }

            @Override
            public List<Turma> listar(int pagina, int tamanho, String professor) {
                return List.of();
            }

            @Override
            public boolean deletarPorId(Long id) {
                return false;
            }
        };

        service = new SilogismoService(fakeSilogismoRepo, fakeTurmaRepo);

        SilogismoRequestDTO requestDTO = new SilogismoRequestDTO(
                "Silogismo Sem Turma",
                premissaMaiorDTO,
                premissaMenorDTO,
                conclusaoDTO,
                999L
        );

        assertThrows(IllegalArgumentException.class, () -> service.criar(requestDTO));
    }

    @Test
    @DisplayName("Deve criar silogismo com análise e validação submetidas aos microsserviços")
    void deveCriarSilogismoComAnaliseSubmetida() {
        SilogismoRepositoryPort fakeSilogismoRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                s.setId(20L);
                return s;
            }

            @Override
            public Optional<Silogismo> buscarPorId(Long id) { return Optional.empty(); }
            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) { return List.of(); }
            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) { return List.of(); }
            @Override
            public boolean deletarPorId(Long id) { return false; }
        };

        TurmaRepositoryPort fakeTurmaRepo = new TurmaRepositoryPort() {
            @Override
            public Turma salvar(Turma t) { return t; }
            @Override
            public Optional<Turma> buscarPorId(Long id) { return Optional.of(new Turma(1L, "Lógica I", "LOG101", "Prof. Aristóteles", Instant.now())); }
            @Override
            public Optional<Turma> buscarPorCodigo(String codigo) { return Optional.empty(); }
            @Override
            public List<Turma> listar(int pagina, int tamanho, String professor) { return List.of(); }
            @Override
            public boolean deletarPorId(Long id) { return false; }
        };

        com.sislogica.api.domain.logic.SilogismoAnalisePort fakeAnalisePort = (maior, menor, conclusao) ->
                new SilogismoDetalhe("AAA-1", "Barbara", true, false, null);

        service = new SilogismoService(fakeSilogismoRepo, fakeTurmaRepo, fakeAnalisePort);

        SilogismoRequestDTO requestDTO = new SilogismoRequestDTO(
                "Barbara Com Analise",
                premissaMaiorDTO,
                premissaMenorDTO,
                conclusaoDTO,
                1L
        );

        SilogismoResponseDTO responseDTO = service.criar(requestDTO);

        assertNotNull(responseDTO);
        assertNotNull(responseDTO.detalhe);
        assertEquals("AAA-1", responseDTO.detalhe.modo());
        assertEquals("Barbara", responseDTO.detalhe.nome());
        assertTrue(responseDTO.detalhe.valido());
        assertFalse(responseDTO.detalhe.reduzivel());
    }

    @Test
    @DisplayName("Deve criar silogismo da 2ª figura com redução formal vinculada")
    void deveCriarSilogismoDaSegundaFiguraComReducao() {
        SilogismoRepositoryPort fakeSilogismoRepo = new SilogismoRepositoryPort() {
            @Override
            public Silogismo salvar(Silogismo s) {
                s.setId(30L);
                return s;
            }
            @Override
            public Optional<Silogismo> buscarPorId(Long id) { return Optional.empty(); }
            @Override
            public List<Silogismo> listarPorTurma(Long turmaId, int pagina, int tamanho) { return List.of(); }
            @Override
            public List<Silogismo> listar(int pagina, int tamanho, String modo) { return List.of(); }
            @Override
            public boolean deletarPorId(Long id) { return false; }
        };

        TurmaRepositoryPort fakeTurmaRepo = new TurmaRepositoryPort() {
            @Override
            public Turma salvar(Turma t) { return t; }
            @Override
            public Optional<Turma> buscarPorId(Long id) { return Optional.of(new Turma(1L, "Lógica I", "LOG101", "Prof. Aristóteles", Instant.now())); }
            @Override
            public Optional<Turma> buscarPorCodigo(String codigo) { return Optional.empty(); }
            @Override
            public List<Turma> listar(int pagina, int tamanho, String professor) { return List.of(); }
            @Override
            public boolean deletarPorId(Long id) { return false; }
        };

        com.sislogica.api.domain.model.Reducao reducaoCelarent = new com.sislogica.api.domain.model.Reducao(
                "EAE-1", "Celarent",
                new Proposicao(Quantificador.E, Termo.M, Termo.T),
                new Proposicao(Quantificador.A, Termo.t, Termo.M),
                new Proposicao(Quantificador.E, Termo.t, Termo.T)
        );

        com.sislogica.api.domain.logic.SilogismoAnalisePort fakeAnalisePort = (maior, menor, conclusao) ->
                new SilogismoDetalhe("EAE-2", "Cesare", true, true, reducaoCelarent);

        service = new SilogismoService(fakeSilogismoRepo, fakeTurmaRepo, fakeAnalisePort);

        ProposicaoDTO cesareMaior = new ProposicaoDTO(Quantificador.E, Termo.T, Termo.M, "Nenhum T é M");
        ProposicaoDTO cesareMenor = new ProposicaoDTO(Quantificador.A, Termo.t, Termo.M, "Todo t é M");
        ProposicaoDTO cesareConc = new ProposicaoDTO(Quantificador.E, Termo.t, Termo.T, "Nenhum t é T");

        SilogismoRequestDTO requestDTO = new SilogismoRequestDTO(
                "Cesare Com Reducao",
                cesareMaior,
                cesareMenor,
                cesareConc,
                1L
        );

        SilogismoResponseDTO responseDTO = service.criar(requestDTO);

        assertNotNull(responseDTO);
        assertNotNull(responseDTO.detalhe);
        assertEquals("EAE-2", responseDTO.detalhe.modo());
        assertEquals("Cesare", responseDTO.detalhe.nome());
        assertTrue(responseDTO.detalhe.valido());
        assertTrue(responseDTO.detalhe.reduzivel());
        assertNotNull(responseDTO.detalhe.reducao());
        assertEquals("EAE-1", responseDTO.detalhe.reducao().modo());
        assertEquals("Celarent", responseDTO.detalhe.reducao().nome());
    }
}
