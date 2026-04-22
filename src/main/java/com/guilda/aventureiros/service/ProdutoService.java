package com.guilda.aventureiros.service;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.json.JsonData;
import com.guilda.aventureiros.marketplace.ProdutoDocument;
import com.guilda.aventureiros.marketplace.AgregacaoResponse;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProdutoService {

    private final ElasticsearchOperations elasticsearchOps;

    public ProdutoService(ElasticsearchOperations elasticsearchOps) {
        this.elasticsearchOps = elasticsearchOps;
    }

    public List<ProdutoDocument> buscarPorNome(String termo) {
        return executar(NativeQuery.builder()
            .withQuery(q -> q.match(m -> m.field("nome").query(termo))).build());
    }

    public List<ProdutoDocument> buscarPorDescricao(String termo) {
        return executar(NativeQuery.builder()
            .withQuery(q -> q.match(m -> m.field("descricao").query(termo))).build());
    }

    public List<ProdutoDocument> buscarPorFrase(String frase) {
        return executar(NativeQuery.builder()
            .withQuery(q -> q.matchPhrase(m -> m.field("descricao").query(frase))).build());
    }

    public List<ProdutoDocument> buscarFuzzy(String termo) {
        return executar(NativeQuery.builder()
            .withQuery(q -> q.fuzzy(f -> f.field("nome").value(termo).fuzziness("AUTO"))).build());
    }

    public List<ProdutoDocument> buscarMultiCampos(String termo) {
        return executar(NativeQuery.builder()
            .withQuery(q -> q.multiMatch(m -> m.fields("nome", "descricao").query(termo))).build());
    }

    public List<ProdutoDocument> buscarComFiltro(String termo, String categoria) {
        return executar(NativeQuery.builder()
            .withQuery(q -> q.bool(b -> b
                .must(m -> m.match(mm -> mm.field("descricao").query(termo)))
                .filter(f -> f.term(t -> t.field("categoria").value(categoria)))
            )).build());
    }

    public List<ProdutoDocument> buscarPorFaixaPreco(Float min, Float max) {
        return executar(NativeQuery.builder()
            .withQuery(q -> q.range(r -> r.field("preco")
                .gte(JsonData.of(min)).lte(JsonData.of(max)))).build());
    }

    public List<ProdutoDocument> buscarAvancado(String categoria, String raridade, Float min, Float max) {
        return executar(NativeQuery.builder()
            .withQuery(q -> q.bool(b -> {
                if (categoria != null && !categoria.isBlank())
                    b.filter(f -> f.term(t -> t.field("categoria").value(categoria)));
                if (raridade != null && !raridade.isBlank())
                    b.filter(f -> f.term(t -> t.field("raridade").value(raridade)));
                if (min != null && max != null)
                    b.filter(f -> f.range(r -> r.field("preco")
                        .gte(JsonData.of(min)).lte(JsonData.of(max))));
                return b;
            })).build());
    }

    public AgregacaoResponse contarPorCategoria() {
        return agregarTerms("por_categoria", "categoria");
    }

    public AgregacaoResponse contarPorRaridade() {
        return agregarTerms("por_raridade", "raridade");
    }

    public Map<String, Object> precoMedio() {
        Query query = NativeQuery.builder()
            .withQuery(q -> q.matchAll(m -> m))
            .withAggregation("preco_medio",
                Aggregation.of(a -> a.avg(avg -> avg.field("preco"))))
            .withMaxResults(0).build();

        SearchHits<ProdutoDocument> hits = elasticsearchOps.search(query, ProdutoDocument.class);
        double valor = 0.0;
        if (hits.getAggregations() instanceof ElasticsearchAggregations ea) {
            var agg = ea.aggregationsAsMap().get("preco_medio");
            if (agg != null) valor = agg.aggregation().getAggregate().avg().value();
        }
        return Map.of("precoMedio", valor);
    }

    public Map<String, Object> faixasPreco() {
        Query query = NativeQuery.builder()
            .withQuery(q -> q.matchAll(m -> m))
            .withAggregation("faixas",
                Aggregation.of(a -> a.range(r -> r.field("preco")
                    .ranges(rv -> rv.key("abaixo_de_100").to(String.valueOf(100)))
                    .ranges(rv -> rv.key("100_a_300").from(String.valueOf(100)).to(String.valueOf(300)))
                    .ranges(rv -> rv.key("300_a_700").from(String.valueOf(300)).to(String.valueOf(700)))
                    .ranges(rv -> rv.key("acima_de_700").from(String.valueOf(700)))
                )))
            .withMaxResults(0).build();

        SearchHits<ProdutoDocument> hits = elasticsearchOps.search(query, ProdutoDocument.class);
        Map<String, Long> faixas = new LinkedHashMap<>();
        if (hits.getAggregations() instanceof ElasticsearchAggregations ea) {
            var agg = ea.aggregationsAsMap().get("faixas");
            if (agg != null) {
                agg.aggregation().getAggregate().range().buckets().array()
                    .forEach(b -> faixas.put(b.key(), b.docCount()));
            }
        }
        return Map.of("faixas", faixas);
    }

    private List<ProdutoDocument> executar(Query query) {
        return elasticsearchOps.search(query, ProdutoDocument.class)
            .getSearchHits().stream()
            .map(SearchHit::getContent)
            .collect(Collectors.toList());
    }

    private AgregacaoResponse agregarTerms(String aggName, String campo) {
        Query query = NativeQuery.builder()
            .withQuery(q -> q.matchAll(m -> m))
            .withAggregation(aggName,
                Aggregation.of(a -> a.terms(t -> t.field(campo).size(50))))
            .withMaxResults(0).build();

        SearchHits<ProdutoDocument> hits = elasticsearchOps.search(query, ProdutoDocument.class);
        Map<String, Long> contagens = new LinkedHashMap<>();
        if (hits.getAggregations() instanceof ElasticsearchAggregations ea) {
            var agg = ea.aggregationsAsMap().get(aggName);
            if (agg != null) {
                agg.aggregation().getAggregate().sterms().buckets().array()
                    .forEach(b -> contagens.put(b.key().stringValue(), b.docCount()));
            }
        }
        return new AgregacaoResponse(campo, contagens);
    }
}
