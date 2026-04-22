package com.guilda.aventureiros.service;

import com.guilda.aventureiros.dto.request.AtualizarAventureiro;
import com.guilda.aventureiros.dto.request.DefinirCompanheiro;
import com.guilda.aventureiros.dto.request.RegistrarAventureiro;
import com.guilda.aventureiros.dto.response.AventureirDetalhe;
import com.guilda.aventureiros.dto.response.AventureirResumo;
import com.guilda.aventureiros.dto.response.CompanheiroResponse;
import com.guilda.aventureiros.exception.RecursoNaoEncontradoException;
import com.guilda.aventureiros.model.AventureiroMemoria;
import com.guilda.aventureiros.model.enums.Classe;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class AventureirosService {

    private final List<AventureiroMemoria> repositorio = new ArrayList<>();
    private final AtomicLong sequencia = new AtomicLong(1);

    public AventureiroMemoria registrar(RegistrarAventureiro req) {
        AventureiroMemoria av = new AventureiroMemoria(sequencia.getAndIncrement(), req.nome(), req.classe(), req.nivel());
        repositorio.add(av);
        return av;
    }

    public List<AventureiroMemoria> listarFiltrado(Classe classe, Boolean ativo, Integer nivelMinimo) {
        return repositorio.stream()
            .filter(a -> classe == null || a.getClasse() == classe)
            .filter(a -> ativo == null || a.isAtivo() == ativo)
            .filter(a -> nivelMinimo == null || a.getNivel() >= nivelMinimo)
            .collect(Collectors.toList());
    }

    public List<AventureirResumo> paginar(List<AventureiroMemoria> lista, int page, int size) {
        int inicio = page * size;
        int fim = Math.min(inicio + size, lista.size());
        if (inicio >= lista.size()) return List.of();
        return lista.subList(inicio, fim).stream().map(this::toResumo).collect(Collectors.toList());
    }

    public AventureirDetalhe consultarPorId(Long id) {
        return toDetalhe(buscar(id));
    }

    public AventureiroMemoria atualizar(Long id, AtualizarAventureiro req) {
        AventureiroMemoria av = buscar(id);
        av.setNome(req.nome());
        av.setClasse(req.classe());
        av.setNivel(req.nivel());
        return av;
    }

    public AventureiroMemoria encerrarVinculo(Long id) {
        AventureiroMemoria av = buscar(id);
        av.setAtivo(false);
        return av;
    }

    public AventureiroMemoria recrutar(Long id) {
        AventureiroMemoria av = buscar(id);
        av.setAtivo(true);
        return av;
    }

    public AventureiroMemoria definirCompanheiro(Long id, DefinirCompanheiro req) {
        AventureiroMemoria av = buscar(id);
        av.setNomeCompanheiro(req.nome());
        av.setEspecieCompanheiro(req.especie());
        av.setLealdadeCompanheiro(req.lealdade());
        return av;
    }

    public void removerCompanheiro(Long id) {
        AventureiroMemoria av = buscar(id);
        av.setNomeCompanheiro(null);
        av.setEspecieCompanheiro(null);
        av.setLealdadeCompanheiro(null);
    }

    public AventureirDetalhe toDetalhe(AventureiroMemoria av) {
        CompanheiroResponse comp = av.temCompanheiro()
            ? new CompanheiroResponse(av.getNomeCompanheiro(), av.getEspecieCompanheiro(), av.getLealdadeCompanheiro())
            : null;
        return new AventureirDetalhe(av.getId(), av.getNome(), av.getClasse(), av.getNivel(), av.isAtivo(), comp);
    }

    private AventureirResumo toResumo(AventureiroMemoria av) {
        return new AventureirResumo(av.getId(), av.getNome(), av.getClasse(), av.getNivel(), av.isAtivo());
    }

    private AventureiroMemoria buscar(Long id) {
        return repositorio.stream()
            .filter(a -> a.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new RecursoNaoEncontradoException("Recurso não encontrado"));
    }
}
