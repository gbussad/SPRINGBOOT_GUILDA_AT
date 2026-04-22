package com.guilda.aventureiros.dto.response;

import com.guilda.aventureiros.model.enums.Especie;

public record CompanheiroResponse(
    String nome,
    Especie especie,
    int lealdade
) {}
