package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.domain.entity.metrica.MetricaDomainGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricaUseCaseConfig {

    @Bean
    public RegistrarHeartbeatUseCase registrarHeartbeatUseCaseBean(MetricaDomainGateway gateway) {

        return new RegistrarHeartbeatUseCaseImpl(gateway);
    }

    @Bean
    public RegistrarPropagandaUseCase registrarPropagandaUseCaseBean(MetricaDomainGateway gateway) {

        return new RegistrarPropagandaUseCaseImpl(gateway);
    }

    @Bean
    public ReadAudienciaUseCase readAudienciaUseCaseBean(MetricaDomainGateway gateway) {

        return new ReadAudienciaUseCaseImpl(gateway);
    }

    @Bean
    public ReadRelatorioPropagandaUseCase readRelatorioPropagandaUseCaseBean(MetricaDomainGateway gateway) {

        return new ReadRelatorioPropagandaUseCaseImpl(gateway);
    }
}
