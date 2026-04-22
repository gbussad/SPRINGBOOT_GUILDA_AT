package com.guilda.aventureiros.dto.request;

import com.guilda.aventureiros.model.enums.Classe;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AtualizarAventureiro(
    @NotBlank(message = "nome é obrigatório") String nome,
    @NotNull(message = "classe é obrigatória") Classe classe,
    @Min(value = 1, message = "nível mínimo é 1") int nivel
) {}
