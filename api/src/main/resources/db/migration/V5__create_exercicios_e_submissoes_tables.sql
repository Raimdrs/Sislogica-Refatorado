-- Migração V5: Criação das tabelas de Exercícios e Submissões de Exercícios (Issue 04)
CREATE TABLE exercicios (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    enunciado TEXT NOT NULL,
    tipo VARCHAR(30) NOT NULL CHECK (tipo IN ('MULTIPLA_ESCOLHA', 'TABELA_VERDADE', 'EQUIVALENCIA')),
    alternativas TEXT[],
    gabarito TEXT NOT NULL,
    explicacao TEXT NOT NULL,
    pontuacao_maxima INTEGER NOT NULL DEFAULT 10 CHECK (pontuacao_maxima > 0),
    criado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_exercicios_tipo ON exercicios(tipo);

CREATE TABLE submissoes_exercicios (
    id BIGSERIAL PRIMARY KEY,
    exercicio_id BIGINT NOT NULL,
    aluno_identificador VARCHAR(120) NOT NULL,
    resposta_submetida TEXT NOT NULL,
    correto BOOLEAN NOT NULL,
    pontuacao_obtida INTEGER NOT NULL CHECK (pontuacao_obtida >= 0),
    explicacao_feedback TEXT NOT NULL,
    passos_resolucao TEXT[],
    submetido_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_submissao_exercicio FOREIGN KEY (exercicio_id) REFERENCES exercicios(id) ON DELETE CASCADE
);

CREATE INDEX idx_submissoes_exercicio_id ON submissoes_exercicios(exercicio_id);
CREATE INDEX idx_submissoes_exercicio_aluno ON submissoes_exercicios(exercicio_id, aluno_identificador);
