package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import com.hvs.ws.back.domain.entity.usuario.UsuarioDomainGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatBanimentoUseCaseConfig {

    @Bean
    public BanirChatUsuarioUseCase banirChatUsuarioUseCaseBean(ChatBanimentoGateway gateway,
                                                              ChatMensagemGateway mensagens) {

        return new BanirChatUsuarioUseCaseImpl(gateway, mensagens);
    }

    @Bean
    public DesbanirChatUsuarioUseCase desbanirChatUsuarioUseCaseBean(ChatBanimentoGateway gateway,
                                                                    ChatMensagemGateway mensagens) {

        return new DesbanirChatUsuarioUseCaseImpl(gateway, mensagens);
    }

    @Bean
    public BanirChatUsuarioPorMensagemUseCase banirChatUsuarioPorMensagemUseCaseBean(
            ChatMensagemGateway mensagens, ChatBanimentoGateway banimentos) {

        return new BanirChatUsuarioPorMensagemUseCaseImpl(mensagens, banimentos);
    }

    @Bean
    public DesbanirChatUsuarioPorMensagemUseCase desbanirChatUsuarioPorMensagemUseCaseBean(
            ChatMensagemGateway mensagens, ChatBanimentoGateway banimentos) {

        return new DesbanirChatUsuarioPorMensagemUseCaseImpl(mensagens, banimentos);
    }

    @Bean
    public ReadChatBanimentoStatusUseCase readChatBanimentoStatusUseCaseBean(ChatBanimentoGateway gateway) {

        return new ReadChatBanimentoStatusUseCaseImpl(gateway);
    }

    @Bean
    public ReadAllChatBanimentosUseCase readAllChatBanimentosUseCaseBean(ChatBanimentoGateway gateway,
                                                                        UsuarioDomainGateway usuarios) {

        return new ReadAllChatBanimentosUseCaseImpl(gateway, usuarios);
    }
}
