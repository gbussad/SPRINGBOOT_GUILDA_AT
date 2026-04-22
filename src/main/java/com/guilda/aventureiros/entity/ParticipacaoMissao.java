package com.guilda.aventureiros.entity;

import com.guilda.aventureiros.entity.enums.PapelMissao;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "participacao_missao", schema = "aventura")
public class ParticipacaoMissao {

    @EmbeddedId
    private ParticipacaoMissaoPK id = new ParticipacaoMissaoPK();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("missaoId")
    @JoinColumn(name = "missao_id")
    private Missao missao;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("aventureiroId")
    @JoinColumn(name = "aventureiro_id")
    private Aventureiro aventureiro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PapelMissao papel;

    @Column(name = "recompensa_ouro")
    private BigDecimal recompensaOuro = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean destaque = false;

    @Column(name = "registrado_em", nullable = false, updatable = false)
    private OffsetDateTime registradoEm = OffsetDateTime.now();

    public ParticipacaoMissao() {}

    public ParticipacaoMissaoPK getId() { return id; }
    public Missao getMissao() { return missao; }
    public void setMissao(Missao missao) { this.missao = missao; }
    public Aventureiro getAventureiro() { return aventureiro; }
    public void setAventureiro(Aventureiro aventureiro) { this.aventureiro = aventureiro; }
    public PapelMissao getPapel() { return papel; }
    public void setPapel(PapelMissao papel) { this.papel = papel; }
    public BigDecimal getRecompensaOuro() { return recompensaOuro; }
    public void setRecompensaOuro(BigDecimal recompensaOuro) { this.recompensaOuro = recompensaOuro; }
    public Boolean getDestaque() { return destaque; }
    public void setDestaque(Boolean destaque) { this.destaque = destaque; }
    public OffsetDateTime getRegistradoEm() { return registradoEm; }
}
