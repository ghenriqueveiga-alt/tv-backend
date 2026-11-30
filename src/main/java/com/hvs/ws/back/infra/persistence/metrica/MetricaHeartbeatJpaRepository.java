package com.hvs.ws.back.infra.persistence.metrica;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface MetricaHeartbeatJpaRepository extends JpaRepository<MetricaHeartbeatEntity, Long> {

    @Query(value = "SELECT COUNT(DISTINCT sessao_id) FROM metrica_heartbeat " +
                   "WHERE criado_em >= :desde", nativeQuery = true)
    long contarEspectadores(@Param("desde") LocalDateTime desde);

    @Query(value = "SELECT estado, COUNT(DISTINCT sessao_id) FROM metrica_heartbeat " +
                   "WHERE criado_em >= :desde GROUP BY estado", nativeQuery = true)
    List<Object[]> contarPorEstado(@Param("desde") LocalDateTime desde);

    /**
     * Espectadores por bloco com o nome do programa. O join é nas tabelas de
     * grade (bloco → programa) porque o batimento guarda só os ids — sem
     * depender de bloco estar ativo hoje.
     */
    @Query(value = "SELECT h.bloco_id, p.nome, COUNT(DISTINCT h.sessao_id) " +
                   "FROM metrica_heartbeat h " +
                   "LEFT JOIN bloco b ON b.id = h.bloco_id " +
                   "LEFT JOIN programa p ON p.id = b.programa_id " +
                   "WHERE h.criado_em >= :desde AND h.bloco_id IS NOT NULL " +
                   "GROUP BY h.bloco_id, p.nome " +
                   "ORDER BY COUNT(DISTINCT h.sessao_id) DESC", nativeQuery = true)
    List<Object[]> contarPorBloco(@Param("desde") LocalDateTime desde);

    /** Série por minuto: bucket YYYY-MM-DD HH:MI + espectadores distintos. */
    @Query(value = "SELECT DATE_FORMAT(criado_em, '%Y-%m-%d %H:%i') AS bucket, " +
                   "COUNT(DISTINCT sessao_id) FROM metrica_heartbeat " +
                   "WHERE criado_em >= :desde GROUP BY bucket ORDER BY bucket", nativeQuery = true)
    List<Object[]> seriePorMinuto(@Param("desde") LocalDateTime desde);

    @Modifying
    @Transactional
    @Query("delete from MetricaHeartbeatEntity h where h.criadoEm < :antes")
    int limparAntesDe(@Param("antes") LocalDateTime antes);
}
