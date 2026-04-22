package com.guilda.aventureiros.model;

import com.guilda.aventureiros.model.enums.Classe;
import com.guilda.aventureiros.model.enums.Especie;

public class AventureiroMemoria {

    private Long id;
    private String nome;
    private Classe classe;
    private int nivel;
    private boolean ativo;
    private String nomeCompanheiro;
    private Especie especieCompanheiro;
    private Integer lealdadeCompanheiro;

    public AventureiroMemoria() {}

    public AventureiroMemoria(Long id, String nome, Classe classe, int nivel) {
        this.id = id;
        this.nome = nome;
        this.classe = classe;
        this.nivel = nivel;
        this.ativo = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) { this.classe = classe; }
    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public String getNomeCompanheiro() { return nomeCompanheiro; }
    public void setNomeCompanheiro(String nomeCompanheiro) { this.nomeCompanheiro = nomeCompanheiro; }
    public Especie getEspecieCompanheiro() { return especieCompanheiro; }
    public void setEspecieCompanheiro(Especie especieCompanheiro) { this.especieCompanheiro = especieCompanheiro; }
    public Integer getLealdadeCompanheiro() { return lealdadeCompanheiro; }
    public void setLealdadeCompanheiro(Integer lealdadeCompanheiro) { this.lealdadeCompanheiro = lealdadeCompanheiro; }
    public boolean temCompanheiro() { return nomeCompanheiro != null; }
}
