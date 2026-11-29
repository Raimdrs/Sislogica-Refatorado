package com.sislogica.api.domain.logic;

import com.sislogica.api.domain.model.Exercicio;
import com.sislogica.api.domain.model.ResultadoAvaliacao;
import com.sislogica.api.domain.model.TipoExercicio;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço de domínio puro que seleciona a estratégia adequada de correção
 * de acordo com o tipo do exercício submetido.
 */
public class AvaliadorSubmissaoDomainService {

    private final Map<TipoExercicio, EstrategiaAvaliacaoExercicio> estrategias;

    public AvaliadorSubmissaoDomainService() {
        this(List.of(
                new AvaliadorMultiplaEscolha(),
                new AvaliadorTabelaVerdade(),
                new AvaliadorEquivalencia()
        ));
    }

    public AvaliadorSubmissaoDomainService(List<EstrategiaAvaliacaoExercicio> listaEstrategias) {
        Map<TipoExercicio, EstrategiaAvaliacaoExercicio> mapa = new EnumMap<>(TipoExercicio.class);
        for (EstrategiaAvaliacaoExercicio estrategia : listaEstrategias) {
            mapa.put(estrategia.tipoSuportado(), estrategia);
        }
        this.estrategias = Map.copyOf(mapa);
    }

    public ResultadoAvaliacao avaliar(Exercicio exercicio, String respostaTexto, List<Boolean> respostaTabelaVerdade) {
        if (exercicio == null) {
            throw new IllegalArgumentException("O exercício é obrigatório para avaliação.");
        }

        EstrategiaAvaliacaoExercicio estrategia = estrategias.get(exercicio.getTipo());
        if (estrategia == null) {
            throw new IllegalArgumentException(
                    "Não há estratégia de avaliação registrada para o tipo de exercício: " + exercicio.getTipo()
            );
        }

        return estrategia.avaliar(exercicio, respostaTexto, respostaTabelaVerdade);
    }
}
