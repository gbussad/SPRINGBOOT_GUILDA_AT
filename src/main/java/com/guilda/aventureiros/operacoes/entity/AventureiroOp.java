package com.guilda.aventureiros.operacoes.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "aventureiro", schema = "operacoes")
public class AventureiroOp {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "aventureiro_op_seq")
    @SequenceGenerator(name = "aventureiro_op_seq", sequenceName = "operacoes.aventureiro_id_seq", allocationSize = 1)
    private Long id;

    @Column(name = "organizacao_id", nullable = false)
    private Long organizacaoId;

    @Column(name = "usuario_cadastro_id", nullable = false)
    private Long usuarioCadastroId;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 30)
    private String classe;

    @Column(nullable = false)
    private Integer nivel;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao = LocalDateTime.now();

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao = LocalDateTime.now();

    @OneToOne(mappedBy = "aventureiro", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private CompanheiroOp companheiro;

    public AventureiroOp() {}

    public Long getId() { return id; }
    public Long getOrganizacaoId() { return organizacaoId; }
    public void setOrganizacaoId(Long v) { this.organizacaoId = v; }
    public Long getUsuarioCadastroId() { return usuarioCadastroId; }
    public void setUsuarioCadastroId(Long v) { this.usuarioCadastroId = v; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getClasse() { return classe; }
    public void setClasse(String classe) { this.classe = classe; }
    public Integer getNivel() { return nivel; }
    public void setNivel(Integer nivel) { this.nivel = nivel; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public CompanheiroOp getCompanheiro() { return companheiro; }
    public void setCompanheiro(CompanheiroOp c) { this.companheiro = c; }
}
