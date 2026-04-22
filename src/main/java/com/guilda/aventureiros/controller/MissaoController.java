package com.guilda.aventureiros.controller;

import com.guilda.aventureiros.dto.request.AdicionarParticipacaoRequest;
import com.guilda.aventureiros.dto.request.CriarMissaoRequest;
import com.guilda.aventureiros.dto.response.MissaoResponse;
import com.guilda.aventureiros.dto.response.RankingAventureiroResponse;
import com.guilda.aventureiros.entity.PainelTaticoMissao;
import com.guilda.aventureiros.entity.enums.NivelPerigo;
import com.guilda.aventureiros.entity.enums.StatusMissao;
import com.guilda.aventureiros.service.MissaoService;
import com.guilda.aventureiros.service.PainelTaticoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@Tag(name = "Missões", description = "Gestão de missões, participações e painel tático")
public class MissaoController {

    private final MissaoService missaoService;
    private final PainelTaticoService painelService;

    public MissaoController(MissaoService missaoService, PainelTaticoService painelService) {
        this.missaoService = missaoService;
        this.painelService = painelService;
    }

    @PostMapping("/v2/missoes")
    @Operation(summary = "Criar missão")
    public ResponseEntity<MissaoResponse> criar(@Valid @RequestBody CriarMissaoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(missaoService.criar(req));
    }

    @GetMapping("/v2/missoes")
    @Operation(summary = "Listar missões com filtros e paginação")
    public ResponseEntity<Page<MissaoResponse>> listar(
            @RequestParam(required = false) StatusMissao status,
            @RequestParam(required = false) NivelPerigo nivelPerigo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return ResponseEntity.ok(missaoService.listar(status, nivelPerigo, inicio, fim, pageable));
    }

    @GetMapping("/v2/missoes/{id}")
    @Operation(summary = "Detalhamento da missão com participantes")
    public ResponseEntity<MissaoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(missaoService.buscarPorId(id));
    }

    @PostMapping("/v2/missoes/{id}/participantes")
    @Operation(summary = "Adicionar participante à missão")
    public ResponseEntity<MissaoResponse> adicionarParticipante(
            @PathVariable Long id,
            @Valid @RequestBody AdicionarParticipacaoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(missaoService.adicionarParticipante(id, req));
    }

    @GetMapping("/v2/missoes/ranking")
    @Operation(summary = "Ranking de aventureiros por participações, recompensas e destaques")
    public ResponseEntity<List<RankingAventureiroResponse>> ranking(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fim,
            @RequestParam(required = false) StatusMissao status) {
        return ResponseEntity.ok(missaoService.ranking(inicio, fim, status));
    }

    @GetMapping("/v2/missoes/relatorio")
    @Operation(summary = "Relatório de missões com métricas no período")
    public ResponseEntity<List<?>> relatorio(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fim) {
        return ResponseEntity.ok(missaoService.relatorio(inicio, fim));
    }

    @GetMapping("/missoes/top15dias")
    @Operation(summary = "Top 10 missões dos últimos 15 dias — resultado cacheado no Redis")
    public ResponseEntity<List<PainelTaticoMissao>> top15Dias() {
        return ResponseEntity.ok(painelService.getTop10UltimosDias());
    }
}
