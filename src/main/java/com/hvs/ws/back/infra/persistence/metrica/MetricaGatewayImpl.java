package com.hvs.ws.back.infra.persistence.metrica;

import com.hvs.ws.back.domain.entity.metrica.*;
import com.hvs.ws.back.infra.persistence.propaganda.PropagandaJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class MetricaGatewayImpl implements MetricaDomainGateway {

    private final MetricaHeartbeatJpaRepository heartbeats;
    private final MetricaPropagandaJpaRepository eventos;
    private final PropagandaJpaRepository propagandas;

    public MetricaGatewayImpl(final MetricaHeartbeatJpaRepository aHeartbeats,
                              final MetricaPropagandaJpaRepository aEventos,
                              final PropagandaJpaRepository aPropagandas) {

        this.heartbeats = aHeartbeats;
        this.eventos = aEventos;
        this.propagandas = aPropagandas;
    }

    @Override
    @Transactional
    public void registrarHeartbeat(final MetricaHeartbeat aHeartbeat) {

        this.heartbeats.save(MetricaHeartbeatEntity.from(aHeartbeat));
    }

    @Override
    @Transactional
    public void registrarPropagandaEvento(final MetricaPropagandaEvento aEvento) {

        this.eventos.save(MetricaPropagandaEntity.from(aEvento));
    }

    @Override
    public long espectadoresDesde(final LocalDateTime aDesde) {

        return this.heartbeats.contarEspectadores(aDesde);
    }

    @Override
    public List<EstadoContagem> espectadoresPorEstado(final LocalDateTime aDesde) {

        return this.heartbeats.contarPorEstado(aDesde).stream()
                .map(linha -> new EstadoContagem(
                        (String) linha[0],
                        ((Number) linha[1]).longValue()))
                .toList();
    }

    @Override
    public List<BlocoContagem> espectadoresPorBloco(final LocalDateTime aDesde) {

        return this.heartbeats.contarPorBloco(aDesde).stream()
                .map(linha -> new BlocoContagem(
                        (Long) linha[0],
                        (String) linha[1],
                        ((Number) linha[2]).longValue()))
                .toList();
    }

    @Override
    public List<AudienciaPonto> serieEspectadores(final LocalDateTime aDesde) {

        return this.heartbeats.seriePorMinuto(aDesde).stream()
                .map(linha -> new AudienciaPonto(
                        (String) linha[0],
                        ((Number) linha[1]).longValue()))
                .toList();
    }

    @Override
    public List<PropagandaMetrica> relatorioPropaganda(final LocalDateTime aDesde) {

        final var agregados = this.eventos.agregadoPorPropaganda(aDesde);
        if (agregados.isEmpty()) return List.of();

        final var nomes = this.propagandas.findAllById(
                        agregados.stream().map(linha -> (Long) linha[0]).toList())
                .stream()
                .collect(Collectors.toMap(entidade -> entidade.getId(), entidade -> entidade.getNome()));

        return agregados.stream()
                .map(linha -> new PropagandaMetrica(
                        (Long) linha[0],
                        nomes.getOrDefault((Long) linha[0], "Sem nome"),
                        ((Number) linha[1]).longValue(),
                        ((Number) linha[2]).longValue(),
                        ((Number) linha[3]).longValue(),
                        ((Number) linha[4]).longValue(),
                        ((Number) linha[5]).longValue()))
                .toList();
    }

    @Override
    @Transactional
    public int limparHeartbeatsAnterioresA(final LocalDateTime aAntesDe) {

        return this.heartbeats.limparAntesDe(aAntesDe);
    }

    @Override
    @Transactional
    public int limparEventosAnterioresA(final LocalDateTime aAntesDe) {

        return this.eventos.limparAntesDe(aAntesDe);
    }
}
