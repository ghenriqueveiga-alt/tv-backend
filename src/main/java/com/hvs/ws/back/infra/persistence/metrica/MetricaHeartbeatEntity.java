package com.hvs.ws.back.infra.persistence.metrica;

import com.hvs.ws.back.domain.entity.metrica.MetricaHeartbeat;
import com.hvs.ws.back.infra.persistence.BasicEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "metrica_heartbeat", indexes = {
        @Index(name = "idx_metrica_hb_criado", columnList = "criado_em"),
        @Index(name = "idx_metrica_hb_sessao", columnList = "sessao_id, criado_em")
})
public class MetricaHeartbeatEntity extends BasicEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sessaoId;
    private Long blocoId;
    private Long programaId;
    private Integer pagina;
    private String estado;
    private LocalDateTime criadoEm;

    public MetricaHeartbeatEntity() {

    }

    public MetricaHeartbeatEntity(final Long id,
                                  final String sessaoId,
                                  final Long blocoId,
                                  final Long programaId,
                                  final Integer pagina,
                                  final String estado,
                                  final LocalDateTime criadoEm) {

        this.id = id;
        this.sessaoId = sessaoId;
        this.blocoId = blocoId;
        this.programaId = programaId;
        this.pagina = pagina;
        this.estado = estado;
        this.criadoEm = criadoEm;
    }

    public static MetricaHeartbeatEntity from(final MetricaHeartbeat aHeartbeat) {

        return new MetricaHeartbeatEntity(
                aHeartbeat.getId(),
                aHeartbeat.getSessaoId(),
                aHeartbeat.getBlocoId(),
                aHeartbeat.getProgramaId(),
                aHeartbeat.getPagina(),
                aHeartbeat.getEstado(),
                aHeartbeat.getCriadoEm());
    }

    @Override
    public Long getId() {
        return this.id;
    }

    public String getSessaoId() {
        return sessaoId;
    }

    public Long getBlocoId() {
        return blocoId;
    }

    public Long getProgramaId() {
        return programaId;
    }

    public Integer getPagina() {
        return pagina;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
