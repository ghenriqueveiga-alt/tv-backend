package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatApelidoGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatApelidoGatewayConfig {

    @Bean
    public ChatApelidoGateway chatApelidoGatewayBean(ChatApelidoJpaRepository repository) {

        return new ChatApelidoGatewayImpl(repository);
    }
}
