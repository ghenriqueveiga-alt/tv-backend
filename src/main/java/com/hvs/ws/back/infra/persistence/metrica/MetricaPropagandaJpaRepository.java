package com.hvs.ws.back.infra.persistence.metrica;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface MetricaPropagandaJpaRepository extends JpaRepository<MetricaPropagandaEntity, Long> {

    /**
     * Agregado por peça: sessões distintas em cada evento. Os quartis saem
     * nas mesmas colunas da consulta, pivotados em Java (COUNT(DISTINCT ...)
     * por evento).
     */
    @Query(value = "SELECT propaganda_id, " +
                   "COUNT(DISTINCT CASE WHEN evento = 'inicio' THEN sessao_id END), " +
                   "COUNT(DISTINCT CASE WHEN evento = 'conclusao' THEN sessao_id END), " +
                   "COUNT(DISTINCT CASE WHEN evento = 'q25' THEN sessao_id END), " +
                   "COUNT(DISTINCT CASE WHEN evento = 'q50' THEN sessao_id END), " +
                   "COUNT(DISTINCT CASE WHEN evento = 'q75' THEN sessao_id END) " +
                   "FROM metrica_propaganda " +
                   "WHERE criado_em >= :desde AND propaganda_id IS NOT NULL " +
                   "GROUP BY propaganda_id", nativeQuery = true)
    List<Object[]> agregadoPorPropaganda(@Param("desde") LocalDateTime desde);

    @Modifying
    @Transactional
    @Query("delete from MetricaPropagandaEntity m where m.criadoEm < :antes")
    int limparAntesDe(@Param("antes") LocalDateTime antes);
}
