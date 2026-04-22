package com.guilda.aventureiros.dto.request;

import com.guilda.aventureiros.entity.enums.ClasseAventureiro;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarAventureiroRequest(
    @NotNull(message = "organizacaoId é obrigatório")
    Long organizacaoId,

    @NotNull(message = "usuarioId é obrigatório")
    Long usuarioId,

    @NotBlank(message = "nome é obrigatório")
    String nome,

    @NotNull(message = "classe é obrigatória")
    ClasseAventureiro classe,

    @Min(value = 1, message = "nivel deve ser maior ou igual a 1")
    int nivel
) {}
