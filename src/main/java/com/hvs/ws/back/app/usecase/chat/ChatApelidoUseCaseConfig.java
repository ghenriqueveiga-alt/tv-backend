package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.domain.entity.chat.ChatApelidoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatApelidoUseCaseConfig {

    @Bean
    public ReadChatApelidoUseCase readChatApelidoUseCaseBean(ChatApelidoGateway gateway) {

        return new ReadChatApelidoUseCaseImpl(gateway);
    }

    @Bean
    public UpdateChatApelidoUseCase updateChatApelidoUseCaseBean(ChatApelidoGateway gateway,
                                                                ChatBanimentoGateway banimentos) {

        return new UpdateChatApelidoUseCaseImpl(gateway, banimentos);
    }
}
