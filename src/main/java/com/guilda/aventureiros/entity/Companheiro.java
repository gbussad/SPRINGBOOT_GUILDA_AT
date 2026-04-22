package com.guilda.aventureiros.entity;

import com.guilda.aventureiros.entity.enums.EspecieCompanheiro;
import jakarta.persistence.*;

@Entity
@Table(name = "companheiro", schema = "aventura")
public class Companheiro {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "companheiro_seq")
    @SequenceGenerator(name = "companheiro_seq", sequenceName = "aventura.companheiro_id_seq", allocationSize = 1)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aventureiro_id", nullable = false, unique = true)
    private Aventureiro aventureiro;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EspecieCompanheiro especie;

    @Column(nullable = false)
    private Integer lealdade;

    public Companheiro() {}

    public Long getId() { return id; }
    public Aventureiro getAventureiro() { return aventureiro; }
    public void setAventureiro(Aventureiro aventureiro) { this.aventureiro = aventureiro; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public EspecieCompanheiro getEspecie() { return especie; }
    public void setEspecie(EspecieCompanheiro especie) { this.especie = especie; }
    public Integer getLealdade() { return lealdade; }
    public void setLealdade(Integer lealdade) { this.lealdade = lealdade; }
}
