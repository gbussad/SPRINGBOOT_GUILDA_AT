package com.guilda.aventureiros.service;

import com.guilda.aventureiros.audit.repository.OrganizacaoRepository;
import com.guilda.aventureiros.dto.request.AdicionarParticipacaoRequest;
import com.guilda.aventureiros.dto.request.CriarMissaoRequest;
import com.guilda.aventureiros.dto.response.MissaoResponse;
import com.guilda.aventureiros.dto.response.RankingAventureiroResponse;
import com.guilda.aventureiros.entity.Aventureiro;
import com.guilda.aventureiros.entity.Missao;
import com.guilda.aventureiros.entity.ParticipacaoMissao;
import com.guilda.aventureiros.entity.ParticipacaoMissaoPK;
import com.guilda.aventureiros.entity.enums.NivelPerigo;
import com.guilda.aventureiros.entity.enums.StatusMissao;
import com.guilda.aventureiros.exception.RecursoNaoEncontradoException;
import com.guilda.aventureiros.repository.AventureiroRepository;
import com.guilda.aventureiros.repository.MissaoRepository;
import com.guilda.aventureiros.repository.ParticipacaoMissaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class MissaoService {

    private final MissaoRepository missaoRepo;
    private final AventureiroRepository aventureiroRepo;
    private final OrganizacaoRepository orgRepo;
    private final ParticipacaoMissaoRepository participacaoRepo;

    public MissaoService(MissaoRepository missaoRepo, AventureiroRepository aventureiroRepo,
                         OrganizacaoRepository orgRepo, ParticipacaoMissaoRepository participacaoRepo) {
        this.missaoRepo = missaoRepo;
        this.aventureiroRepo = aventureiroRepo;
        this.orgRepo = orgRepo;
        this.participacaoRepo = participacaoRepo;
    }

    public MissaoResponse criar(CriarMissaoRequest req) {
        var org = orgRepo.findById(req.organizacaoId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Organização não encontrada: " + req.organizacaoId()));
        Missao m = new Missao();
        m.setOrganizacao(org);
        m.setTitulo(req.titulo());
        m.setNivelPerigo(req.nivelPerigo());
        return MissaoResponse.from(missaoRepo.save(m));
    }

    @Transactional(readOnly = true)
    public Page<MissaoResponse> listar(StatusMissao status, NivelPerigo nivelPerigo,
                                       OffsetDateTime inicio, OffsetDateTime fim, Pageable pageable) {
        Specification<Missao> spec = Specification
            .where(MissaoRepository.comStatus(status))
            .and(MissaoRepository.comNivelPerigo(nivelPerigo))
            .and(MissaoRepository.aPartirDe(inicio))
            .and(MissaoRepository.ate(fim));
        return missaoRepo.findAll(spec, pageable).map(MissaoResponse::from);
    }

    @Transactional(readOnly = true)
    public MissaoResponse buscarPorId(Long id) {
        return MissaoResponse.from(missaoRepo.findByIdComParticipantes(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Missão não encontrada: " + id)));
    }

    public MissaoResponse adicionarParticipante(Long missaoId, AdicionarParticipacaoRequest req) {
        Missao missao = missaoRepo.findById(missaoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Missão não encontrada: " + missaoId));

        if (missao.getStatus() == StatusMissao.CONCLUIDA || missao.getStatus() == StatusMissao.CANCELADA)
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                "Não é possível adicionar participantes a uma missão " + missao.getStatus());

        Aventureiro av = aventureiroRepo.findById(req.aventureiroId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Aventureiro não encontrado: " + req.aventureiroId()));

        if (!av.getAtivo())
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Aventureiro inativo não pode participar de missões");

        if (av.getOrganizacao() != null && missao.getOrganizacao() != null
                && !av.getOrganizacao().getId().equals(missao.getOrganizacao().getId()))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Aventureiro pertence a outra organização");

        var pk = new ParticipacaoMissaoPK(missaoId, req.aventureiroId());
        if (participacaoRepo.existsById(pk))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Aventureiro já participa dessa missão");

        ParticipacaoMissao p = new ParticipacaoMissao();
        p.setMissao(missao);
        p.setAventureiro(av);
        p.setPapel(req.papel());
        p.setRecompensaOuro(req.recompensaOuro() != null ? req.recompensaOuro() : BigDecimal.ZERO);
        p.setDestaque(req.destaque());
        participacaoRepo.save(p);

        return MissaoResponse.from(missaoRepo.findByIdComParticipantes(missaoId).orElseThrow());
    }

    @Transactional(readOnly = true)
    public List<RankingAventureiroResponse> ranking(OffsetDateTime inicio, OffsetDateTime fim, StatusMissao status) {
        return participacaoRepo.ranking(inicio, fim, status).stream()
            .map(row -> new RankingAventureiroResponse(
                ((Number) row[0]).longValue(),
                (String) row[1],
                ((Number) row[2]).longValue(),
                (BigDecimal) row[3],
                ((Number) row[4]).longValue()
            )).toList();
    }

    @Transactional(readOnly = true)
    public List<Object[]> relatorio(OffsetDateTime inicio, OffsetDateTime fim) {
        return missaoRepo.relatorioMissoesNoPeriodo(inicio, fim);
    }
}
