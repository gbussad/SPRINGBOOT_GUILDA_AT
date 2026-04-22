package com.guilda.aventureiros.controller;

import com.guilda.aventureiros.dto.request.AtualizarAventureiro;
import com.guilda.aventureiros.dto.request.DefinirCompanheiro;
import com.guilda.aventureiros.dto.request.RegistrarAventureiro;
import com.guilda.aventureiros.dto.response.AventureirDetalhe;
import com.guilda.aventureiros.dto.response.AventureirResumo;
import com.guilda.aventureiros.model.AventureiroMemoria;
import com.guilda.aventureiros.model.enums.Classe;
import com.guilda.aventureiros.service.AventureirosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/aventureiros")
@Validated
@Tag(name = "Aventureiros (memória)", description = "TP1 — API em memória, dados não persistidos")
public class AventureirosController {

    private final AventureirosService service;

    public AventureirosController(AventureirosService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Registrar aventureiro")
    public ResponseEntity<AventureirDetalhe> registrar(@Valid @RequestBody RegistrarAventureiro req) {
        AventureiroMemoria av = service.registrar(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.toDetalhe(av));
    }

    @GetMapping
    @Operation(summary = "Listar aventureiros com filtros e paginação")
    public ResponseEntity<List<AventureirResumo>> listar(
            @Parameter @RequestParam(required = false) Classe classe,
            @Parameter @RequestParam(required = false) Boolean ativo,
            @Parameter @RequestParam(required = false) Integer nivelMinimo,
            @Parameter @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        List<AventureiroMemoria> filtrados = service.listarFiltrado(classe, ativo, nivelMinimo);
        List<AventureirResumo> pagina = service.paginar(filtrados, page, size);
        int totalPages = (int) Math.ceil((double) filtrados.size() / size);
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Total-Count", String.valueOf(filtrados.size()));
        headers.set("X-Page", String.valueOf(page));
        headers.set("X-Size", String.valueOf(size));
        headers.set("X-Total-Pages", String.valueOf(totalPages));
        return ResponseEntity.ok().headers(headers).body(pagina);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar aventureiro por id")
    public ResponseEntity<AventureirDetalhe> consultar(@PathVariable Long id) {
        return ResponseEntity.ok(service.consultarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar dados do aventureiro")
    public ResponseEntity<AventureirDetalhe> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarAventureiro req) {
        AventureiroMemoria av = service.atualizar(id, req);
        return ResponseEntity.ok(service.toDetalhe(av));
    }

    @PatchMapping("/{id}/encerrar")
    @Operation(summary = "Encerrar vínculo com a guilda")
    public ResponseEntity<AventureirDetalhe> encerrar(@PathVariable Long id) {
        AventureiroMemoria av = service.encerrarVinculo(id);
        return ResponseEntity.ok(service.toDetalhe(av));
    }

    @PatchMapping("/{id}/recrutar")
    @Operation(summary = "Recrutar aventureiro novamente")
    public ResponseEntity<AventureirDetalhe> recrutar(@PathVariable Long id) {
        AventureiroMemoria av = service.recrutar(id);
        return ResponseEntity.ok(service.toDetalhe(av));
    }

    @PutMapping("/{id}/companheiro")
    @Operation(summary = "Definir ou substituir companheiro")
    public ResponseEntity<AventureirDetalhe> definirCompanheiro(
            @PathVariable Long id,
            @Valid @RequestBody DefinirCompanheiro req) {
        AventureiroMemoria av = service.definirCompanheiro(id, req);
        return ResponseEntity.ok(service.toDetalhe(av));
    }

    @DeleteMapping("/{id}/companheiro")
    @Operation(summary = "Remover companheiro")
    public ResponseEntity<Void> removerCompanheiro(@PathVariable Long id) {
        service.removerCompanheiro(id);
        return ResponseEntity.noContent().build();
    }
}
