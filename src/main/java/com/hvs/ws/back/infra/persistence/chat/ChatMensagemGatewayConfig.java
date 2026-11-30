package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatMensagemGatewayConfig {

    @Bean
    public ChatMensagemGateway chatMensagemGatewayBean(ChatMensagemJpaRepository repository) {

        return new ChatMensagemGatewayImpl(repository);
    }
}
