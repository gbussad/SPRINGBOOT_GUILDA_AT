package com.guilda.aventureiros.entity;

import com.guilda.aventureiros.audit.entity.Organizacao;
import com.guilda.aventureiros.entity.enums.NivelPerigo;
import com.guilda.aventureiros.entity.enums.StatusMissao;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "missao", schema = "aventura")
public class Missao {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "missao_seq")
    @SequenceGenerator(name = "missao_seq", sequenceName = "aventura.missao_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizacao_id")
    private Organizacao organizacao;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_perigo", nullable = false, length = 30)
    private NivelPerigo nivelPerigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusMissao status = StatusMissao.PLANEJADA;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm = OffsetDateTime.now();

    @Column(name = "inicio_em")
    private OffsetDateTime inicioEm;

    @Column(name = "termino_em")
    private OffsetDateTime terminoEm;

    @OneToMany(mappedBy = "missao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParticipacaoMissao> participacoes = new ArrayList<>();

    public Missao() {}

    public Long getId() { return id; }
    public Organizacao getOrganizacao() { return organizacao; }
    public void setOrganizacao(Organizacao org) { this.organizacao = org; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public NivelPerigo getNivelPerigo() { return nivelPerigo; }
    public void setNivelPerigo(NivelPerigo nivelPerigo) { this.nivelPerigo = nivelPerigo; }
    public StatusMissao getStatus() { return status; }
    public void setStatus(StatusMissao status) { this.status = status; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public OffsetDateTime getInicioEm() { return inicioEm; }
    public void setInicioEm(OffsetDateTime inicioEm) { this.inicioEm = inicioEm; }
    public OffsetDateTime getTerminoEm() { return terminoEm; }
    public void setTerminoEm(OffsetDateTime terminoEm) { this.terminoEm = terminoEm; }
    public List<ParticipacaoMissao> getParticipacoes() { return participacoes; }
}
