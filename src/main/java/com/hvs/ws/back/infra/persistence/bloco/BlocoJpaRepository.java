package com.hvs.ws.back.infra.persistence.bloco;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BlocoJpaRepository extends JpaRepository<BlocoEntity, Long>, JpaSpecificationExecutor<BlocoEntity> {

    Optional<BlocoEntity> findByUuid(String uuid);

    /** Blocos ativos do mesmo horário (e página, quando informada) em todos os
     *  dias — base para replicar uma propaganda em vários dias de uma vez. */
    @Query("select b from BlocoEntity b " +
           "where b.statusDesc = 'Active' and b.horario = :horario " +
           "and (:gradeId is null or b.grade.id = :gradeId) " +
           "order by b.diaSemanaDesc")
    List<BlocoEntity> findAtivosPorHorario(@Param("horario") String horario,
                                           @Param("gradeId") Long gradeId);
}
