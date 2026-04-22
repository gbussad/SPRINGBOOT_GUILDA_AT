package com.guilda.aventureiros.dto.request;

import com.guilda.aventureiros.entity.enums.PapelMissao;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AdicionarParticipacaoRequest(
    @NotNull(message = "aventureiroId é obrigatório")
    Long aventureiroId,

    @NotNull(message = "papel é obrigatório")
    PapelMissao papel,

    BigDecimal recompensaOuro,

    boolean destaque
) {}
