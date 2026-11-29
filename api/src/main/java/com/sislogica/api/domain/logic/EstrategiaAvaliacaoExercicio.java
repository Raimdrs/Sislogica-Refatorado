package com.sislogica.api.domain.logic;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.ResultadoAvaliacao;
import com.sislogica.api.domain.model.TipoExercicio;

import java.util.List;

/**
 * Estratégia de avaliação para um tipo específico de exercício de lógica formal.
 */
public interface EstrategiaAvaliacaoExercicio {

    TipoExercicio tipoSuportado();

    ResultadoAvaliacao avaliar(Exercicio exercicio, String respostaTexto, List<Boolean> respostaTabelaVerdade);
}
