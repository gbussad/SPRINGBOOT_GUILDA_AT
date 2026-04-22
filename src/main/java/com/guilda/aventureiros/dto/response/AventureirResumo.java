package com.guilda.aventureiros.dto.response;

import com.guilda.aventureiros.model.enums.Classe;

public record AventureirResumo(
    Long id,
    String nome,
    Classe classe,
    int nivel,
    boolean ativo
) {}
