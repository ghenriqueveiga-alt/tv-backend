package com.hvs.ws.back.infra.persistence.metrica;

import com.hvs.ws.back.domain.entity.metrica.MetricaPropagandaEvento;
import com.hvs.ws.back.infra.persistence.BasicEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "metrica_propaganda", indexes = {
        @Index(name = "idx_metrica_pr_criado", columnList = "criado_em"),
        @Index(name = "idx_metrica_pr_peca", columnList = "propaganda_id, evento")
})
public class MetricaPropagandaEntity extends BasicEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sessaoId;
    private Long propagandaId;
    private Long blocoId;
    private String evento;
    private LocalDateTime criadoEm;

    public MetricaPropagandaEntity() {

    }

    public MetricaPropagandaEntity(final Long id,
                                   final String sessaoId,
                                   final Long propagandaId,
                                   final Long blocoId,
                                   final String evento,
                                   final LocalDateTime criadoEm) {

        this.id = id;
        this.sessaoId = sessaoId;
        this.propagandaId = propagandaId;
        this.blocoId = blocoId;
        this.evento = evento;
        this.criadoEm = criadoEm;
    }

    public static MetricaPropagandaEntity from(final MetricaPropagandaEvento aEvento) {

        return new MetricaPropagandaEntity(
                aEvento.getId(),
                aEvento.getSessaoId(),
                aEvento.getPropagandaId(),
                aEvento.getBlocoId(),
                aEvento.getEvento(),
                aEvento.getCriadoEm());
    }

    @Override
    public Long getId() {
        return this.id;
    }

    public String getSessaoId() {
        return sessaoId;
    }

    public Long getPropagandaId() {
        return propagandaId;
    }

    public Long getBlocoId() {
        return blocoId;
    }

    public String getEvento() {
        return evento;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
