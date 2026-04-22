package com.guilda.aventureiros.audit.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "permissions", schema = "audit")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String code;

    // NOT NULL no banco
    @Column(nullable = false, length = 255)
    private String descricao;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getDescricao() { return descricao; }
}
