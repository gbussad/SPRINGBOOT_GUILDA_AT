package com.guilda.aventureiros.service;

import com.guilda.aventureiros.entity.PainelTaticoMissao;
import com.guilda.aventureiros.repository.PainelTaticoRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PainelTaticoService {

    private final PainelTaticoRepository repository;

    public PainelTaticoService(PainelTaticoRepository repository) {
        this.repository = repository;
    }

    /*
     * Usei @Cacheable do Spring Cache com Redis para evitar executar essa query
     * repetidamente. A materialized view faz COUNT, AVG, SUM e MAX com múltiplos
     * JOINs — é uma consulta pesada. Com o cache, a primeira chamada executa a
     * query e armazena o resultado no Redis por 60 segundos (TTL configurado no
     * application.properties). Enquanto o cache estiver válido, as chamadas
     * seguintes retornam do Redis sem tocar no banco.
     */
    @Cacheable("top15dias")
    public List<PainelTaticoMissao> getTop10UltimosDias() {
        LocalDateTime dataLimite = LocalDateTime.now().minusDays(15);
        return repository.findTop10UltimosDias(dataLimite);
    }
}
