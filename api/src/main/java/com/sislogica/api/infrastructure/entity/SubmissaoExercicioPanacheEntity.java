package com.sislogica.api.infrastructure.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "submissoes_exercicios")
public class SubmissaoExercicioPanacheEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "exercicio_id", nullable = false)
    public ExercicioPanacheEntity exercicio;

    @Column(name = "aluno_identificador", nullable = false, length = 120)
    public String alunoIdentificador;

    @Column(name = "resposta_submetida", nullable = false, columnDefinition = "TEXT")
    public String respostaSubmetida;

    @Column(name = "correto", nullable = false)
    public boolean correto;

    @Column(name = "pontuacao_obtida", nullable = false)
    public int pontuacaoObtida;

    @Column(name = "explicacao_feedback", nullable = false, columnDefinition = "TEXT")
    public String explicacaoFeedback;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "passos_resolucao")
    public List<String> passosResolucao;

    @CreationTimestamp
    @Column(name = "submetido_em", updatable = false)
    public Instant submetidoEm;
}
