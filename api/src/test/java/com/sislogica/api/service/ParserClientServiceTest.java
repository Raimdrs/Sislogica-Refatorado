package com.sislogica.api.service;

import com.sislogica.api.dto.EquivalenciaRequestDTO;
import com.sislogica.api.dto.EquivalenciaResponseDTO;
import com.sislogica.api.dto.ParseExpressaoRequestDTO;
import com.sislogica.api.dto.ParseExpressaoResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParserClientServiceTest {

    private ParserClientService service;

    @BeforeEach
    void setUp() {
        service = new ParserClientService();
    }

    @Test
    @DisplayName("Deve analisar expressão proposicional e retornar variáveis e AST em JSON")
    void deveAnalisarExpressaoComSucesso() {
        ParseExpressaoResponseDTO response = service.analisarExpressao(
                new ParseExpressaoRequestDTO("(P & Q) -> R")
        );

        assertTrue(response.valida());
        assertEquals(List.of("P", "Q", "R"), response.variaveis());
        assertTrue(response.astJson().contains("\"operator\":\"IMPLIES\""));
    }

    @Test
    @DisplayName("Deve validar equivalência lógica pela porta de saída")
    void deveValidarEquivalenciaPelaPorta() {
        EquivalenciaResponseDTO response = service.validarEquivalencia(
                new EquivalenciaRequestDTO("~(P ^ Q)", "~P v ~Q")
        );

        assertTrue(response.equivalentes());
        assertNull(response.contraexemplo());
    }

    @Test
    @DisplayName("Deve rejeitar DTOs nulos com IllegalArgumentException")
    void deveRejeitarDtosNulos() {
        assertThrows(IllegalArgumentException.class, () -> service.analisarExpressao(null));
        assertThrows(IllegalArgumentException.class, () -> service.validarEquivalencia(null));
    }
}
