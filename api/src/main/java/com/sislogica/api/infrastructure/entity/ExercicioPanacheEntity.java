package com.sislogica.api.infrastructure.entity;

import com.sislogica.api.domain.model.TipoExercicio;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "exercicios")
public class ExercicioPanacheEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "titulo", nullable = false, length = 150)
    public String titulo;

    @Column(name = "enunciado", nullable = false, columnDefinition = "TEXT")
    public String enunciado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    public TipoExercicio tipo;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "alternativas")
    public List<String> alternativas;

    @Column(name = "gabarito", nullable = false, columnDefinition = "TEXT")
    public String gabarito;

    @Column(name = "explicacao", nullable = false, columnDefinition = "TEXT")
    public String explicacao;

    @Column(name = "pontuacao_maxima", nullable = false)
    public int pontuacaoMaxima;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    public Instant criadoEm;
}
