package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatBanimentoGatewayConfig {

    @Bean
    public ChatBanimentoGateway chatBanimentoGatewayBean(ChatBanimentoJpaRepository repository) {

        return new ChatBanimentoGatewayImpl(repository);
    }
}
