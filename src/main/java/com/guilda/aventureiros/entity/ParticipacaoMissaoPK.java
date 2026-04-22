package com.guilda.aventureiros.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ParticipacaoMissaoPK implements Serializable {

    @Column(name = "missao_id")
    private Long missaoId;

    @Column(name = "aventureiro_id")
    private Long aventureiroId;

    public ParticipacaoMissaoPK() {}

    public ParticipacaoMissaoPK(Long missaoId, Long aventureiroId) {
        this.missaoId = missaoId;
        this.aventureiroId = aventureiroId;
    }

    public Long getMissaoId() { return missaoId; }
    public Long getAventureiroId() { return aventureiroId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParticipacaoMissaoPK pk)) return false;
        return Objects.equals(missaoId, pk.missaoId) && Objects.equals(aventureiroId, pk.aventureiroId);
    }

    @Override
    public int hashCode() { return Objects.hash(missaoId, aventureiroId); }
}
