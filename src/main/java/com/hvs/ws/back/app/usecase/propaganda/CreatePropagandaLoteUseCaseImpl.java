package com.hvs.ws.back.app.usecase.propaganda;

import com.hvs.ws.back.app.command.propaganda.CreatePropagandaLoteCommand;
import com.hvs.ws.back.app.output.propaganda.CreatePropagandaLoteOutput;
import com.hvs.ws.back.domain.entity.bloco.Bloco;
import com.hvs.ws.back.domain.entity.bloco.BlocoDomainGateway;
import com.hvs.ws.back.domain.entity.bloco.BlocoId;
import com.hvs.ws.back.domain.entity.bloco.DiaSemana;
import com.hvs.ws.back.domain.entity.propaganda.Propaganda;
import com.hvs.ws.back.domain.entity.propaganda.PropagandaDomainGateway;
import com.hvs.ws.back.domain.entity.propaganda.PropagandaPosicao;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import io.vavr.control.Try;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static io.vavr.API.Try;

/**
 * Cria a mesma propaganda em vários dias num único request.
 *
 * O alvo de cada dia é o bloco que ocupa o MESMO horário (e a mesma página da
 * grade) do bloco base — é esse bloco que o player consulta no intervalo, então
 * sem isso a propaganda de outro dia nunca apareceria. Dias sem bloco naquele
 * horário voltam em {@code aIgnorados} em vez de derrubar o lote inteiro.
 */
public class CreatePropagandaLoteUseCaseImpl extends CreatePropagandaLoteUseCase {

    private final PropagandaDomainGateway propagandaGateway;
    private final BlocoDomainGateway blocoGateway;

    public CreatePropagandaLoteUseCaseImpl(final PropagandaDomainGateway aPropagandaGateway,
                                           final BlocoDomainGateway aBlocoGateway) {

        this.propagandaGateway = aPropagandaGateway;
        this.blocoGateway = aBlocoGateway;
    }

    @Override
    @Transactional
    public Either<Notification, CreatePropagandaLoteOutput> execute(final CreatePropagandaLoteCommand aIn) {

        final var notification = Notification.create();

        final PropagandaPosicao posicao = PropagandaPosicao.findByCode(aIn.aPosicaoCode());

        if (posicao == null) {

            return Either.left(Notification
                    .create(new Erro("'position' cannot be null or unknown: " + aIn.aPosicaoCode())));
        }

        final Resolucao resolucao = this.resolverBlocos(aIn, notification);

        if (notification.hasError()) {

            return Either.left(notification);
        }

        if (resolucao.blocos().isEmpty()) {

            return Either.left(Notification
                    .create(new Erro("'days' does not point to any block at this time.")));
        }

        // Valida uma vez: nome/duração/ordem são os mesmos para todos os dias.
        final List<Propaganda> propagandas = new ArrayList<>();

        for (Bloco bloco : resolucao.blocos()) {

            final Long blocoId = bloco.getId().getValue();
            final Integer ordem = aIn.aOrdem() != null
                    ? aIn.aOrdem()
                    : this.propagandaGateway.nextOrdem(blocoId, posicao);

            propagandas.add(Propaganda.create(blocoId,
                                              posicao.getCode(),
                                              aIn.aNome(),
                                              aIn.aDuracaoSeg(),
                                              aIn.aArquivoId(),
                                              aIn.aUrlVideo(),
                                              ordem,
                                              aIn.aPagina()));
        }

        propagandas.forEach(propaganda -> propaganda.validate(notification));

        if (notification.hasError()) {

            return Either.left(notification);
        }

        // Uma transação para o lote: se um dia falhar, nenhum fica gravado.
        return Try.of(() -> this.criar(propagandas, resolucao))
                  .toEither()
                  .bimap(Notification::create, Function.identity());
    }

    private CreatePropagandaLoteOutput criar(final List<Propaganda> aPropagandas,
                                             final Resolucao aResolucao) {

        final List<CreatePropagandaLoteOutput.Item> criadas = new ArrayList<>();

        for (int i = 0; i < aPropagandas.size(); i++) {

            final Propaganda propaganda = this.propagandaGateway.create(aPropagandas.get(i));
            final DiaSemana dia = aResolucao.blocos().get(i).getDiaSemana();

            criadas.add(CreatePropagandaLoteOutput.Item
                    .from(propaganda)
                    .comDiaSemana(dia != null ? dia.getDesc() : null));
        }

        return new CreatePropagandaLoteOutput(criadas, aResolucao.ignorados());
    }

    /**
     * Blocos que vão receber a propaganda. Com {@code aBlocoIds} usa os ids
     * informados; senão replica o horário/página do bloco base nos dias pedidos.
     */
    private Resolucao resolverBlocos(final CreatePropagandaLoteCommand aIn,
                                     final Notification aNotification) {

        final Map<Long, Bloco> alvos = new LinkedHashMap<>();
        final List<String> ignorados = new ArrayList<>();

        if (aIn.aBlocoIds() != null && !aIn.aBlocoIds().isEmpty()) {

            for (Long id : aIn.aBlocoIds()) {

                final Optional<Bloco> bloco = id != null
                        ? this.blocoGateway.read(BlocoId.from(id))
                        : Optional.empty();

                if (bloco.isEmpty()) {

                    aNotification.append(new Erro("The block with id: " + id + " could not be found."));
                    continue;
                }

                alvos.put(id, bloco.get());
            }

            return new Resolucao(new ArrayList<>(alvos.values()), ignorados);
        }

        if (aIn.aBlocoId() == null) {

            aNotification.append(new Erro("'block' cannot be null"));

            return new Resolucao(List.of(), ignorados);
        }

        final Optional<Bloco> baseOpt = this.blocoGateway.read(BlocoId.from(aIn.aBlocoId()));

        if (baseOpt.isEmpty()) {

            aNotification.append(new Erro("The block with id: " + aIn.aBlocoId() + " could not be found."));

            return new Resolucao(List.of(), ignorados);
        }

        final Bloco base = baseOpt.get();
        final Long gradeId = base.getGrade() != null ? base.getGrade().getId().getValue() : null;
        final List<Bloco> doHorario = this.blocoGateway.readByHorario(base.getHorario(), gradeId);

        final LinkedHashSet<DiaSemana> dias = new LinkedHashSet<>();

        if (aIn.aDias() == null || aIn.aDias().isEmpty()) {

            if (base.getDiaSemana() != null) {

                dias.add(base.getDiaSemana());
            }
        } else {

            for (String dia : aIn.aDias()) {

                final DiaSemana diaSemana = diaDeSemana(dia);

                if (diaSemana == null) {

                    aNotification.append(new Erro("Unknown weekday: " + dia));
                } else {

                    dias.add(diaSemana);
                }
            }
        }

        for (DiaSemana dia : dias) {

            final var encontrados = doHorario.stream()
                    .filter(bloco -> bloco.getDiaSemana() == dia)
                    .toList();

            // Dia sem bloco nesse horário: não é erro do lote, só não existe
            // onde pendurar a propaganda — volta para o chamador saber.
            if (encontrados.isEmpty()) {

                ignorados.add(dia.getDesc() + " - sem bloco as " + base.getHorario());
                continue;
            }

            encontrados.forEach(bloco -> alvos.put(bloco.getId().getValue(), bloco));
        }

        return new Resolucao(new ArrayList<>(alvos.values()), ignorados);
    }

    private static DiaSemana diaDeSemana(final String aDia) {

        if (aDia == null || aDia.isBlank()) {

            return null;
        }

        final String valor = aDia.trim();
        final DiaSemana porCodigo = DiaSemana.findByCode(valor.toUpperCase(Locale.ROOT));

        return porCodigo != null ? porCodigo : DiaSemana.findByDesc(valor);
    }

    private record Resolucao(List<Bloco> blocos, List<String> ignorados) {
    }
}
