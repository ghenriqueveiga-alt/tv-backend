package com.hvs.ws.back.app.output.propaganda;

import com.hvs.ws.back.domain.entity.propaganda.Propaganda;

import java.util.List;

/**
 * Resultado da criação em lote: o que foi criado (uma propaganda por bloco/dia)
 * e os dias que ficaram de fora por não terem bloco naquele horário/página.
 */
public record CreatePropagandaLoteOutput(List<Item> aCriadas,
                                         List<String> aIgnorados) {

    public record Item(Long aId,
                       String aUuid,
                       Long aBlocoId,
                       String aDiaSemana,
                       String aPosicao,
                       Integer aOrdem,
                       Integer aPagina) {

        public static Item from(final Propaganda aPropaganda) {

            return new Item(
                    aPropaganda.getId().getValue(),
                    aPropaganda.getUuid().getValue(),
                    aPropaganda.getBloco() != null ? aPropaganda.getBloco().getId().getValue() : null,
                    null,
                    aPropaganda.getPosicao() != null ? aPropaganda.getPosicao().getDesc() : null,
                    aPropaganda.getOrdem(),
                    aPropaganda.getPagina());
        }

        public Item comDiaSemana(final String aDiaSemana) {

            return new Item(aId, aUuid, aBlocoId, aDiaSemana, aPosicao, aOrdem, aPagina);
        }
    }
}
