package com.guilda.aventureiros.dto.response;

import java.math.BigDecimal;

public record RankingAventureiroResponse(
    Long aventureiroId,
    String nome,
    Long totalParticipacoes,
    BigDecimal totalRecompensa,
    Long totalDestaques
) {}
