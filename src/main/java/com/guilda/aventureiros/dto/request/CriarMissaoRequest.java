package com.guilda.aventureiros.dto.request;

import com.guilda.aventureiros.entity.enums.NivelPerigo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarMissaoRequest(
    @NotNull(message = "organizacaoId é obrigatório")
    Long organizacaoId,

    @NotBlank(message = "titulo é obrigatório")
    String titulo,

    @NotNull(message = "nivelPerigo é obrigatório")
    NivelPerigo nivelPerigo
) {}
