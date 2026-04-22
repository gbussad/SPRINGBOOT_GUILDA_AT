package com.guilda.aventureiros.tatico;

import com.guilda.aventureiros.entity.PainelTaticoMissao;
import com.guilda.aventureiros.repository.PainelTaticoRepository;
import com.guilda.aventureiros.service.PainelTaticoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PainelTaticoService — cache Redis")
class PainelTaticoServiceTest {

    @Mock PainelTaticoRepository repository;
    @InjectMocks PainelTaticoService service;

    @Test
    @DisplayName("Deve retornar lista do repositório para os últimos 15 dias")
    void deveRetornarTop10() {
        PainelTaticoMissao missao = new PainelTaticoMissao();
        when(repository.findTop10UltimosDias(any(LocalDateTime.class))).thenReturn(List.of(missao));

        List<PainelTaticoMissao> resultado = service.getTop10UltimosDias();

        assertThat(resultado).hasSize(1);
        verify(repository, times(1)).findTop10UltimosDias(any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não há missões no período")
    void deveRetornarVazioSemMissoes() {
        when(repository.findTop10UltimosDias(any(LocalDateTime.class))).thenReturn(List.of());

        assertThat(service.getTop10UltimosDias()).isEmpty();
    }

    @Test
    @DisplayName("Deve calcular data limite de 15 dias atrás")
    void deveUsarDataCorreta() {
        when(repository.findTop10UltimosDias(any(LocalDateTime.class))).thenReturn(List.of());

        LocalDateTime antes = LocalDateTime.now().minusDays(15).minusSeconds(1);
        service.getTop10UltimosDias();
        LocalDateTime depois = LocalDateTime.now().minusDays(15).plusSeconds(1);

        verify(repository).findTop10UltimosDias(argThat(data ->
            data.isAfter(antes) && data.isBefore(depois)));
    }
}
