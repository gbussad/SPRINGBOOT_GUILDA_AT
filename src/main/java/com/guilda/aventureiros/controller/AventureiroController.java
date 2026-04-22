package com.guilda.aventureiros.controller;

import com.guilda.aventureiros.dto.request.CriarAventureiroRequest;
import com.guilda.aventureiros.dto.request.DefinirCompanheiroRequest;
import com.guilda.aventureiros.dto.response.AventureiroResponse;
import com.guilda.aventureiros.entity.enums.ClasseAventureiro;
import com.guilda.aventureiros.service.AventureiroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/aventureiros")
@Tag(name = "Aventureiros", description = "Gestão de aventureiros com persistência JPA")
public class AventureiroController {

    private final AventureiroService service;

    public AventureiroController(AventureiroService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Registrar aventureiro")
    public ResponseEntity<AventureiroResponse> criar(@Valid @RequestBody CriarAventureiroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(req));
    }

    @GetMapping
    @Operation(summary = "Listar aventureiros com filtros e paginação")
    public ResponseEntity<Page<AventureiroResponse>> listar(
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) ClasseAventureiro classe,
            @RequestParam(required = false) Integer nivelMinimo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String ordenarPor) {
        var pageable = PageRequest.of(page, size, Sort.by(ordenarPor).ascending());
        var resultado = service.listar(ativo, classe, nivelMinimo, pageable);
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Total-Count", String.valueOf(resultado.getTotalElements()));
        headers.set("X-Total-Pages", String.valueOf(resultado.getTotalPages()));
        headers.set("X-Page", String.valueOf(page));
        headers.set("X-Size", String.valueOf(size));
        return ResponseEntity.ok().headers(headers).body(resultado);
    }

    @GetMapping("/busca")
    @Operation(summary = "Busca textual parcial por nome")
    public ResponseEntity<Page<AventureiroResponse>> buscarPorNome(
            @RequestParam String nome,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("nome").ascending());
        return ResponseEntity.ok(service.buscarPorNome(nome, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Perfil completo do aventureiro")
    public ResponseEntity<AventureiroResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar nome, classe e nível")
    public ResponseEntity<AventureiroResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CriarAventureiroRequest req) {
        return ResponseEntity.ok(service.atualizar(id, req.nome(), req.classe(), req.nivel()));
    }

    @PatchMapping("/{id}/encerrar")
    @Operation(summary = "Encerrar vínculo com a guilda")
    public ResponseEntity<AventureiroResponse> encerrar(@PathVariable Long id) {
        return ResponseEntity.ok(service.encerrar(id));
    }

    @PatchMapping("/{id}/recrutar")
    @Operation(summary = "Recrutar aventureiro novamente")
    public ResponseEntity<AventureiroResponse> recrutar(@PathVariable Long id) {
        return ResponseEntity.ok(service.recrutar(id));
    }

    @PutMapping("/{id}/companheiro")
    @Operation(summary = "Definir ou substituir companheiro")
    public ResponseEntity<AventureiroResponse> definirCompanheiro(
            @PathVariable Long id,
            @Valid @RequestBody DefinirCompanheiroRequest req) {
        return ResponseEntity.ok(service.definirCompanheiro(id, req.nome(), req.especie(), req.lealdade()));
    }

    @DeleteMapping("/{id}/companheiro")
    @Operation(summary = "Remover companheiro")
    public ResponseEntity<Void> removerCompanheiro(@PathVariable Long id) {
        service.removerCompanheiro(id);
        return ResponseEntity.noContent().build();
    }
}
