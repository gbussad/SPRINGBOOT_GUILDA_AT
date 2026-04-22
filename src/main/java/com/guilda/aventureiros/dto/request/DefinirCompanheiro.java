package com.guilda.aventureiros.dto.request;

import com.guilda.aventureiros.model.enums.Especie;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DefinirCompanheiro(
    @NotBlank(message = "nome do companheiro é obrigatório") String nome,
    @NotNull(message = "especie é obrigatória") Especie especie,
    @Min(0) @Max(100) int lealdade
) {}
