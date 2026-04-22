package com.guilda.aventureiros.dto.response;

import com.guilda.aventureiros.entity.Aventureiro;
import com.guilda.aventureiros.entity.Companheiro;
import com.guilda.aventureiros.entity.enums.ClasseAventureiro;
import com.guilda.aventureiros.entity.enums.EspecieCompanheiro;

import java.time.OffsetDateTime;

public record AventureiroResponse(
    Long id,
    Long organizacaoId,
    String nome,
    ClasseAventureiro classe,
    int nivel,
    boolean ativo,
    OffsetDateTime criadoEm,
    CompanheiroInfo companheiro
) {
    public record CompanheiroInfo(String nome, EspecieCompanheiro especie, int lealdade) {}

    public static AventureiroResponse from(Aventureiro a) {
        CompanheiroInfo comp = null;
        if (a.getCompanheiro() != null) {
            Companheiro c = a.getCompanheiro();
            comp = new CompanheiroInfo(c.getNome(), c.getEspecie(), c.getLealdade());
        }
        return new AventureiroResponse(
            a.getId(), a.getOrganizacao().getId(),
            a.getNome(), a.getClasse(), a.getNivel(),
            a.getAtivo(), a.getCriadoEm(), comp
        );
    }
}
