package com.sislogica.api.domain.logic;

import com.sislogica.api.domain.model.Proposicao;
import com.sislogica.api.domain.model.SilogismoDetalhe;

/**
 * Porta de saída do domínio para validação, identificação de figura/modo
 * e redução formal de silogismos aristotélicos através de microsserviços.
 *
 * Segue os princípios da Clean Architecture, mantendo o domínio puro e agnóstico
 * a protocolos de rede ou detalhes de infraestrutura.
 */
public interface SilogismoAnalisePort {

    /**
     * Submete as três proposições categóricas à validação das regras aristotélicas,
     * identificação de modo e figura, e redução formal para a 1ª figura quando aplicável.
     *
     * @param premissaMaior Premissa Maior do silogismo
     * @param premissaMenor Premissa Menor do silogismo
     * @param conclusao Conclusão do silogismo
     * @return Detalhes completos de análise (valido, modo, nome, reduzivel, reducao, erros)
     */
    SilogismoDetalhe analisar(Proposicao premissaMaior, Proposicao premissaMenor, Proposicao conclusao);
}
