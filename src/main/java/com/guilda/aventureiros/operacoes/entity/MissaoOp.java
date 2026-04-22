package com.guilda.aventureiros.operacoes.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "missao", schema = "operacoes")
public class MissaoOp {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "missao_op_seq")
    @SequenceGenerator(name = "missao_op_seq", sequenceName = "operacoes.missao_id_seq", allocationSize = 1)
    private Long id;

    @Column(name = "organizacao_id", nullable = false)
    private Long organizacaoId;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(name = "nivel_perigo", nullable = false, length = 20)
    private String nivelPerigo;

    @Column(nullable = false, length = 20)
    private String status = "PLANEJADA";

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao = LocalDateTime.now();

    @Column(name = "data_inicio")
    private LocalDateTime dataInicio;

    @Column(name = "data_fim")
    private LocalDateTime dataFim;

    @OneToMany(mappedBy = "missao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParticipacaoMissaoOp> participacoes = new ArrayList<>();

    public MissaoOp() {}

    public Long getId() { return id; }
    public Long getOrganizacaoId() { return organizacaoId; }
    public void setOrganizacaoId(Long v) { this.organizacaoId = v; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getNivelPerigo() { return nivelPerigo; }
    public void setNivelPerigo(String nivelPerigo) { this.nivelPerigo = nivelPerigo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public LocalDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDateTime v) { this.dataInicio = v; }
    public LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(LocalDateTime v) { this.dataFim = v; }
    public List<ParticipacaoMissaoOp> getParticipacoes() { return participacoes; }
}
