package com.hvs.ws.back.domain.entity.bloco;

import com.hvs.ws.back.app.command.bloco.BlocoSearchQuery;
import com.hvs.ws.back.domain.pagination.Pagination;

import java.util.List;
import java.util.Optional;

public interface BlocoDomainGateway {

    Bloco create(Bloco aBloco);

    Optional<Bloco> read(BlocoId aId);

    Optional<Bloco> readByUuid(BlocoUuid aUuid);

    /** Blocos ativos do mesmo horário em todos os dias (opcionalmente só os da
     *  mesma página da grade) — usado para replicar propaganda em vários dias. */
    List<Bloco> readByHorario(String aHorario, Long aGradeId);

    Pagination<Bloco> readAll(BlocoSearchQuery aQuery);

    Bloco update(Bloco aBloco);

    Bloco patch(Bloco aBloco);

    void delete(Bloco aBloco);
}