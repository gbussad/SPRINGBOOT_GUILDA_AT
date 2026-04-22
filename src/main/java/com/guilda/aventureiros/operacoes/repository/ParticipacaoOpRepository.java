package com.guilda.aventureiros.operacoes.repository;

import com.guilda.aventureiros.operacoes.entity.ParticipacaoMissaoOp;
import com.guilda.aventureiros.operacoes.entity.pk.ParticipacaoOpPK;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipacaoOpRepository extends JpaRepository<ParticipacaoMissaoOp, ParticipacaoOpPK> {}
