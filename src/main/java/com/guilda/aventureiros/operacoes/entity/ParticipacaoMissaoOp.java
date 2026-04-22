package com.guilda.aventureiros.operacoes.entity;

import com.guilda.aventureiros.operacoes.entity.pk.ParticipacaoOpPK;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "participacao_missao", schema = "operacoes")
public class ParticipacaoMissaoOp {

    @EmbeddedId
    private ParticipacaoOpPK id = new ParticipacaoOpPK();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("missaoId")
    @JoinColumn(name = "missao_id")
    private MissaoOp missao;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("aventureiroId")
    @JoinColumn(name = "aventureiro_id")
    private AventureiroOp aventureiro;

    @Column(nullable = false, length = 40)
    private String papel;

    @Column(name = "recompensa_ouro", precision = 10, scale = 2)
    private BigDecimal recompensaOuro = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean destaque = false;

    @Column(name = "data_registro")
    private LocalDateTime dataRegistro = LocalDateTime.now();

    public ParticipacaoMissaoOp() {}

    public ParticipacaoOpPK getId() { return id; }
    public MissaoOp getMissao() { return missao; }
    public void setMissao(MissaoOp missao) { this.missao = missao; }
    public AventureiroOp getAventureiro() { return aventureiro; }
    public void setAventureiro(AventureiroOp av) { this.aventureiro = av; }
    public String getPapel() { return papel; }
    public void setPapel(String papel) { this.papel = papel; }
    public BigDecimal getRecompensaOuro() { return recompensaOuro; }
    public void setRecompensaOuro(BigDecimal v) { this.recompensaOuro = v; }
    public Boolean getDestaque() { return destaque; }
    public void setDestaque(Boolean v) { this.destaque = v; }
    public LocalDateTime getDataRegistro() { return dataRegistro; }
}
