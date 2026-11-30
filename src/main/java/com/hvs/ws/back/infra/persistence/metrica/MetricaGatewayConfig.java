package com.hvs.ws.back.infra.persistence.metrica;

import com.hvs.ws.back.domain.entity.metrica.MetricaDomainGateway;
import com.hvs.ws.back.infra.persistence.propaganda.PropagandaJpaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricaGatewayConfig {

    @Bean
    public MetricaDomainGateway metricaDomainGatewayBean(
            MetricaHeartbeatJpaRepository heartbeats,
            MetricaPropagandaJpaRepository eventos,
            PropagandaJpaRepository propagandas) {

        return new MetricaGatewayImpl(heartbeats, eventos, propagandas);
    }
}
