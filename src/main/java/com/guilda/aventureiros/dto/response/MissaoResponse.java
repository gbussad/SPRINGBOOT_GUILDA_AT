package com.guilda.aventureiros.dto.response;

import com.guilda.aventureiros.entity.Missao;
import com.guilda.aventureiros.entity.enums.NivelPerigo;
import com.guilda.aventureiros.entity.enums.PapelMissao;
import com.guilda.aventureiros.entity.enums.StatusMissao;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record MissaoResponse(
    Long id,
    Long organizacaoId,
    String titulo,
    NivelPerigo nivelPerigo,
    StatusMissao status,
    OffsetDateTime criadoEm,
    OffsetDateTime inicioEm,
    OffsetDateTime terminoEm,
    List<ParticipanteInfo> participantes
) {
    public record ParticipanteInfo(
        Long aventureiroId,
        String nomeAventureiro,
        PapelMissao papel,
        BigDecimal recompensaOuro,
        boolean destaque
    ) {}

    public static MissaoResponse from(Missao m) {
        List<ParticipanteInfo> parts = m.getParticipacoes().stream()
            .map(p -> new ParticipanteInfo(
                p.getAventureiro().getId(),
                p.getAventureiro().getNome(),
                p.getPapel(),
                p.getRecompensaOuro(),
                p.getDestaque()
            )).toList();
        return new MissaoResponse(
            m.getId(), m.getOrganizacao().getId(),
            m.getTitulo(), m.getNivelPerigo(), m.getStatus(),
            m.getCriadoEm(), m.getInicioEm(), m.getTerminoEm(), parts
        );
    }
}
