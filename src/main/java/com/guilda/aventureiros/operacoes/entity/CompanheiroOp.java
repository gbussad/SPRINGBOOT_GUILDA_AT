package com.guilda.aventureiros.operacoes.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "companheiro", schema = "operacoes")
public class CompanheiroOp {

    @Id
    @Column(name = "aventureiro_id")
    private Long aventureiroId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "aventureiro_id")
    private AventureiroOp aventureiro;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 40)
    private String especie;

    @Column(name = "indice_lealdade", nullable = false)
    private Integer indiceLealdade;

    public CompanheiroOp() {}

    public Long getAventureiroId() { return aventureiroId; }
    public AventureiroOp getAventureiro() { return aventureiro; }
    public void setAventureiro(AventureiroOp av) { this.aventureiro = av; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }
    public Integer getIndiceLealdade() { return indiceLealdade; }
    public void setIndiceLealdade(Integer v) { this.indiceLealdade = v; }
}
