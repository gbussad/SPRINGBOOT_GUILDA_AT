package com.guilda.aventureiros.service;

import com.guilda.aventureiros.audit.entity.Organizacao;
import com.guilda.aventureiros.audit.entity.Usuario;
import com.guilda.aventureiros.audit.repository.OrganizacaoRepository;
import com.guilda.aventureiros.audit.repository.UsuarioRepository;
import com.guilda.aventureiros.dto.request.CriarAventureiroRequest;
import com.guilda.aventureiros.dto.response.AventureiroResponse;
import com.guilda.aventureiros.entity.Aventureiro;
import com.guilda.aventureiros.entity.Companheiro;
import com.guilda.aventureiros.entity.enums.ClasseAventureiro;
import com.guilda.aventureiros.entity.enums.EspecieCompanheiro;
import com.guilda.aventureiros.exception.RecursoNaoEncontradoException;
import com.guilda.aventureiros.repository.AventureiroRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AventureiroService {

    private final AventureiroRepository aventureiroRepo;
    private final OrganizacaoRepository orgRepo;
    private final UsuarioRepository usuarioRepo;

    public AventureiroService(AventureiroRepository aventureiroRepo,
                               OrganizacaoRepository orgRepo,
                               UsuarioRepository usuarioRepo) {
        this.aventureiroRepo = aventureiroRepo;
        this.orgRepo = orgRepo;
        this.usuarioRepo = usuarioRepo;
    }

    public AventureiroResponse criar(CriarAventureiroRequest req) {
        Organizacao org = orgRepo.findById(req.organizacaoId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Organização não encontrada: " + req.organizacaoId()));
        Usuario usuario = usuarioRepo.findById(req.usuarioId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + req.usuarioId()));

        Aventureiro av = new Aventureiro();
        av.setOrganizacao(org);
        av.setUsuario(usuario);
        av.setNome(req.nome());
        av.setClasse(req.classe());
        av.setNivel(req.nivel());
        av.setAtivo(true);
        return AventureiroResponse.from(aventureiroRepo.save(av));
    }

    @Transactional(readOnly = true)
    public Page<AventureiroResponse> listar(Boolean ativo, ClasseAventureiro classe, Integer nivelMinimo, Pageable pageable) {
        return aventureiroRepo.buscarComFiltros(ativo, classe, nivelMinimo, pageable)
            .map(AventureiroResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<AventureiroResponse> buscarPorNome(String nome, Pageable pageable) {
        return aventureiroRepo.findByNomeContainingIgnoreCase(nome, pageable)
            .map(AventureiroResponse::from);
    }

    @Transactional(readOnly = true)
    public AventureiroResponse buscarPorId(Long id) {
        return AventureiroResponse.from(aventureiroRepo.findByIdComCompanheiro(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Aventureiro não encontrado: " + id)));
    }

    public AventureiroResponse atualizar(Long id, String nome, ClasseAventureiro classe, int nivel) {
        Aventureiro av = buscarEntidade(id);
        av.setNome(nome);
        av.setClasse(classe);
        av.setNivel(nivel);
        return AventureiroResponse.from(aventureiroRepo.save(av));
    }

    public AventureiroResponse encerrar(Long id) {
        Aventureiro av = buscarEntidade(id);
        av.setAtivo(false);
        return AventureiroResponse.from(aventureiroRepo.save(av));
    }

    public AventureiroResponse recrutar(Long id) {
        Aventureiro av = buscarEntidade(id);
        av.setAtivo(true);
        return AventureiroResponse.from(aventureiroRepo.save(av));
    }

    public AventureiroResponse definirCompanheiro(Long id, String nome, EspecieCompanheiro especie, int lealdade) {
        Aventureiro av = aventureiroRepo.findByIdComCompanheiro(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Aventureiro não encontrado: " + id));
        if (av.getCompanheiro() != null) {
            av.getCompanheiro().setNome(nome);
            av.getCompanheiro().setEspecie(especie);
            av.getCompanheiro().setLealdade(lealdade);
        } else {
            Companheiro comp = new Companheiro();
            comp.setAventureiro(av);
            comp.setNome(nome);
            comp.setEspecie(especie);
            comp.setLealdade(lealdade);
            av.setCompanheiro(comp);
        }
        return AventureiroResponse.from(aventureiroRepo.save(av));
    }

    public AventureiroResponse removerCompanheiro(Long id) {
        Aventureiro av = aventureiroRepo.findByIdComCompanheiro(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Aventureiro não encontrado: " + id));
        av.setCompanheiro(null);
        return AventureiroResponse.from(aventureiroRepo.save(av));
    }

    private Aventureiro buscarEntidade(Long id) {
        return aventureiroRepo.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Aventureiro não encontrado: " + id));
    }
}
