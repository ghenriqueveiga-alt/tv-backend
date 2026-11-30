package com.hvs.ws.back.domain.entity.propaganda;

import com.hvs.ws.back.domain.entity.Entity;
import com.hvs.ws.back.domain.entity.arquivo.Arquivo;
import com.hvs.ws.back.domain.entity.bloco.Bloco;
import com.hvs.ws.back.domain.validation.ValidationHandler;

import java.util.Objects;

public class Propaganda extends Entity<PropagandaId> {

    private final PropagandaUuid uuid;
    private final PropagandaStatus status;
    private final Bloco bloco;
    private final PropagandaPosicao posicao;
    private final String nome;
    private final Integer duracaoSeg;
    private final Arquivo arquivo;
    /** URL de um vídeo externo (YouTube) exibido no lugar do slate. */
    private final String urlVideo;
    private final Integer ordem;
    /** Página da grade (aba de episódios) a que a propaganda pertence. */
    private final Integer pagina;

    private Propaganda(final PropagandaId id,
                       final PropagandaUuid uuid,
                       final PropagandaStatus status,
                       final Bloco bloco,
                       final PropagandaPosicao posicao,
                       final String nome,
                       final Integer duracaoSeg,
                       final Arquivo arquivo,
                       final String urlVideo,
                       final Integer ordem,
                       final Integer pagina) {

        super(id);
        this.uuid = uuid;
        this.status = status;
        this.bloco = bloco;
        this.posicao = posicao;
        this.nome = nome;
        this.duracaoSeg = duracaoSeg;
        this.arquivo = arquivo;
        this.urlVideo = urlVideo;
        this.ordem = ordem;
        this.pagina = pagina;
    }

    public static Propaganda create(final Long aBlocoId,
                                    final String aPosicaoCode,
                                    final String aNome,
                                    final Integer aDuracaoSeg,
                                    final Long aArquivoId,
                                    final String aUrlVideo,
                                    final Integer aOrdem,
                                    final Integer aPagina) {

        return new Propaganda(
                PropagandaId.from(-1L),
                PropagandaUuid.unique(),
                PropagandaStatus.ACTIVE,
                aBlocoId != null ? Bloco.from(aBlocoId) : null,
                aPosicaoCode != null ? PropagandaPosicao.findByCode(aPosicaoCode) : null,
                aNome,
                aDuracaoSeg,
                aArquivoId != null ? Arquivo.from(aArquivoId) : null,
                normalizarUrlVideo(aUrlVideo),
                aOrdem,
                aPagina);
    }

    public static Propaganda patch(final Long aId,
                                   final String aNome,
                                   final Integer aDuracaoSeg,
                                   final Integer aOrdem,
                                   final Long aArquivoId,
                                   final Boolean aRemoverArquivo,
                                   final String aUrlVideo,
                                   final Integer aPagina,
                                   final Propaganda aPropagandaDB) {

        // Arquivo: id troca o vídeo, `remover` desassocia, ausência mantém o atual.
        final Arquivo arquivo;
        if (Boolean.TRUE.equals(aRemoverArquivo)) {
            arquivo = null;
        } else if (aArquivoId != null) {
            arquivo = Arquivo.from(aArquivoId);
        } else {
            arquivo = aPropagandaDB.getArquivo();
        }

        // URL: valor grava, vazio apaga, ausência mantém a atual.
        final String urlVideo;
        if (aUrlVideo == null) {
            urlVideo = aPropagandaDB.getUrlVideo();
        } else {
            urlVideo = normalizarUrlVideo(aUrlVideo);
        }

        return new Propaganda(
                aId != null ? PropagandaId.from(aId) : aPropagandaDB.getId(),
                aPropagandaDB.getUuid(),
                aPropagandaDB.getStatus(),
                aPropagandaDB.getBloco(),
                aPropagandaDB.getPosicao(),
                aNome != null ? aNome : aPropagandaDB.getNome(),
                aDuracaoSeg != null ? aDuracaoSeg : aPropagandaDB.getDuracaoSeg(),
                arquivo,
                urlVideo,
                aOrdem != null ? aOrdem : aPropagandaDB.getOrdem(),
                aPagina != null ? aPagina : aPropagandaDB.getPagina());
    }

    public static Propaganda from(final Long aId,
                                  final String aUuid,
                                  final String aStatusDesc,
                                  final Bloco aBloco,
                                  final String aPosicaoDesc,
                                  final String aNome,
                                  final Integer aDuracaoSeg,
                                  final Arquivo aArquivo,
                                  final String aUrlVideo,
                                  final Integer aOrdem,
                                  final Integer aPagina) {

        return new Propaganda(
                aId != null ? PropagandaId.from(aId) : null,
                aUuid != null ? PropagandaUuid.from(aUuid) : null,
                aStatusDesc != null ? PropagandaStatus.findByDesc(aStatusDesc) : null,
                aBloco,
                aPosicaoDesc != null ? PropagandaPosicao.findByDesc(aPosicaoDesc) : null,
                aNome,
                aDuracaoSeg,
                aArquivo,
                aUrlVideo,
                aOrdem,
                aPagina);
    }

    public static Propaganda from(final Long aId) {

        return new Propaganda(
                aId != null ? PropagandaId.from(aId) : null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    private static String normalizarUrlVideo(final String aUrlVideo) {

        if (aUrlVideo == null || aUrlVideo.isBlank()) {
            return null;
        }

        return aUrlVideo.trim();
    }

    @Override
    public void validate(ValidationHandler aHandler) {

        new PropagandaValidator(aHandler, this).validate();
    }

    public PropagandaUuid getUuid() {
        return uuid;
    }
    public PropagandaStatus getStatus() {
        return status;
    }
    public Bloco getBloco() {
        return bloco;
    }
    public PropagandaPosicao getPosicao() {
        return posicao;
    }
    public String getNome() {
        return nome;
    }
    public Integer getDuracaoSeg() {
        return duracaoSeg;
    }
    public Arquivo getArquivo() {
        return arquivo;
    }
    public String getUrlVideo() {
        return urlVideo;
    }
    public Integer getOrdem() {
        return ordem;
    }
    public Integer getPagina() {
        return pagina;
    }

    @Override
    public boolean equals(Object o) {

        if (o == null || getClass() != o.getClass())
            return false;

        if (!super.equals(o))
            return false;

        Propaganda propaganda = (Propaganda) o;

        return Objects.equals(uuid, propaganda.uuid) &&
                status == propaganda.status &&
                Objects.equals(bloco, propaganda.bloco) &&
                posicao == propaganda.posicao &&
                Objects.equals(nome, propaganda.nome) &&
                Objects.equals(duracaoSeg, propaganda.duracaoSeg) &&
                Objects.equals(arquivo, propaganda.arquivo) &&
                Objects.equals(urlVideo, propaganda.urlVideo) &&
                Objects.equals(ordem, propaganda.ordem) &&
                Objects.equals(pagina, propaganda.pagina);
    }

    @Override
    public int hashCode() {

        return Objects.hash(
                super.hashCode(),
                uuid,
                status,
                bloco,
                posicao,
                nome,
                duracaoSeg,
                arquivo,
                urlVideo,
                ordem,
                pagina);
    }
}
