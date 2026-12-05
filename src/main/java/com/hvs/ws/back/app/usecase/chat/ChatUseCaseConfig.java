package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatUseCaseConfig {

    @Bean
    public CreateChatMensagemUseCase createChatMensagemUseCaseBean(ChatMensagemGateway gateway,
                                                                  ChatBanimentoGateway banimentos) {

        return new CreateChatMensagemUseCaseImpl(gateway, banimentos);
    }

    @Bean
    public ReadChatMensagensUseCase readChatMensagensUseCaseBean(ChatMensagemGateway gateway,
                                                                ChatBanimentoGateway banimentos) {

        return new ReadChatMensagensUseCaseImpl(gateway, banimentos);
    }

    @Bean
    public DeleteChatMensagemUseCase deleteChatMensagemUseCaseBean(ChatMensagemGateway gateway,
                                                                  ChatBanimentoGateway banimentos) {

        return new DeleteChatMensagemUseCaseImpl(gateway, banimentos);
    }

    @Bean
    public RestoreChatMensagemUseCase restoreChatMensagemUseCaseBean(ChatMensagemGateway gateway,
                                                                    ChatBanimentoGateway banimentos) {

        return new RestoreChatMensagemUseCaseImpl(gateway, banimentos);
    }

    @Bean
    public ReadChatMensagemOriginalUseCase readChatMensagemOriginalUseCaseBean(ChatMensagemGateway gateway) {

        return new ReadChatMensagemOriginalUseCaseImpl(gateway);
    }

    @Bean
    public ClearChatMensagensUseCase clearChatMensagensUseCaseBean(ChatMensagemGateway gateway) {

        return new ClearChatMensagensUseCaseImpl(gateway);
    }
}
