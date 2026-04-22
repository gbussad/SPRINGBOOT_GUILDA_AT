package com.guilda.aventureiros.controller;

import com.guilda.aventureiros.marketplace.AgregacaoResponse;
import com.guilda.aventureiros.marketplace.ProdutoDocument;
import com.guilda.aventureiros.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/produtos")
@Tag(name = "Marketplace", description = "Busca e análise de produtos no marketplace da Guilda")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping("/busca/nome")
    @Operation(summary = "Busca por nome do produto")
    public ResponseEntity<List<ProdutoDocument>> buscarPorNome(@RequestParam String termo) {
        return ResponseEntity.ok(service.buscarPorNome(termo));
    }

    @GetMapping("/busca/descricao")
    @Operation(summary = "Busca por descrição do produto")
    public ResponseEntity<List<ProdutoDocument>> buscarPorDescricao(@RequestParam String termo) {
        return ResponseEntity.ok(service.buscarPorDescricao(termo));
    }

    @GetMapping("/busca/frase")
    @Operation(summary = "Busca por frase exata na descrição")
    public ResponseEntity<List<ProdutoDocument>> buscarPorFrase(@RequestParam String termo) {
        return ResponseEntity.ok(service.buscarPorFrase(termo));
    }

    @GetMapping("/busca/fuzzy")
    @Operation(summary = "Busca fuzzy — tolerante a erros de digitação")
    public ResponseEntity<List<ProdutoDocument>> buscarFuzzy(@RequestParam String termo) {
        return ResponseEntity.ok(service.buscarFuzzy(termo));
    }

    @GetMapping("/busca/multicampos")
    @Operation(summary = "Busca em múltiplos campos (nome e descrição)")
    public ResponseEntity<List<ProdutoDocument>> buscarMultiCampos(@RequestParam String termo) {
        return ResponseEntity.ok(service.buscarMultiCampos(termo));
    }

    @GetMapping("/busca/com-filtro")
    @Operation(summary = "Busca textual na descrição + filtro por categoria")
    public ResponseEntity<List<ProdutoDocument>> buscarComFiltro(
            @RequestParam String termo,
            @RequestParam String categoria) {
        return ResponseEntity.ok(service.buscarComFiltro(termo, categoria));
    }

    @GetMapping("/busca/faixa-preco")
    @Operation(summary = "Busca por faixa de preço")
    public ResponseEntity<List<ProdutoDocument>> buscarPorFaixaPreco(
            @RequestParam Float min,
            @RequestParam Float max) {
        return ResponseEntity.ok(service.buscarPorFaixaPreco(min, max));
    }

    @GetMapping("/busca/avancada")
    @Operation(summary = "Busca avançada: categoria + raridade + faixa de preço")
    public ResponseEntity<List<ProdutoDocument>> buscarAvancado(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String raridade,
            @RequestParam(required = false) Float min,
            @RequestParam(required = false) Float max) {
        return ResponseEntity.ok(service.buscarAvancado(categoria, raridade, min, max));
    }

    @GetMapping("/agregacoes/por-categoria")
    @Operation(summary = "Quantidade de produtos por categoria")
    public ResponseEntity<AgregacaoResponse> porCategoria() {
        return ResponseEntity.ok(service.contarPorCategoria());
    }

    @GetMapping("/agregacoes/por-raridade")
    @Operation(summary = "Quantidade de produtos por raridade")
    public ResponseEntity<AgregacaoResponse> porRaridade() {
        return ResponseEntity.ok(service.contarPorRaridade());
    }

    @GetMapping("/agregacoes/preco-medio")
    @Operation(summary = "Preço médio dos produtos")
    public ResponseEntity<Map<String, Object>> precoMedio() {
        return ResponseEntity.ok(service.precoMedio());
    }

    @GetMapping("/agregacoes/faixas-preco")
    @Operation(summary = "Produtos agrupados em faixas de preço")
    public ResponseEntity<Map<String, Object>> faixasPreco() {
        return ResponseEntity.ok(service.faixasPreco());
    }
}
