package com.guilda.aventureiros.dto.request;

import com.guilda.aventureiros.entity.enums.EspecieCompanheiro;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DefinirCompanheiroRequest(
    @NotBlank(message = "nome é obrigatório")
    String nome,

    @NotNull(message = "especie é obrigatória")
    EspecieCompanheiro especie,

    @Min(value = 0, message = "lealdade deve ser entre 0 e 100")
    @Max(value = 100, message = "lealdade deve ser entre 0 e 100")
    int lealdade
) {}
