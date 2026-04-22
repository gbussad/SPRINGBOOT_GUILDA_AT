package com.guilda.aventureiros.dto.response;

import com.guilda.aventureiros.model.enums.Classe;

public record AventureirDetalhe(
    Long id,
    String nome,
    Classe classe,
    int nivel,
    boolean ativo,
    CompanheiroResponse companheiro
) {}
