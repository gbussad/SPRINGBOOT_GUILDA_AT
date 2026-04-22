package com.guilda.aventureiros.operacoes.entity.pk;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ParticipacaoOpPK implements Serializable {

    private Long missaoId;
    private Long aventureiroId;

    public ParticipacaoOpPK() {}
    public ParticipacaoOpPK(Long missaoId, Long aventureiroId) {
        this.missaoId = missaoId;
        this.aventureiroId = aventureiroId;
    }

    public Long getMissaoId() { return missaoId; }
    public void setMissaoId(Long v) { this.missaoId = v; }
    public Long getAventureiroId() { return aventureiroId; }
    public void setAventureiroId(Long v) { this.aventureiroId = v; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ParticipacaoOpPK pk)) return false;
        return Objects.equals(missaoId, pk.missaoId) && Objects.equals(aventureiroId, pk.aventureiroId);
    }

    @Override
    public int hashCode() { return Objects.hash(missaoId, aventureiroId); }
}
