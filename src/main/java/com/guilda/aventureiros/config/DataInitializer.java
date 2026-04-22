package com.guilda.aventureiros.config;

import com.guilda.aventureiros.audit.entity.Organizacao;
import com.guilda.aventureiros.audit.entity.Usuario;
import com.guilda.aventureiros.audit.repository.OrganizacaoRepository;
import com.guilda.aventureiros.audit.repository.UsuarioRepository;
import com.guilda.aventureiros.entity.*;
import com.guilda.aventureiros.entity.enums.*;
import com.guilda.aventureiros.operacoes.entity.*;
import com.guilda.aventureiros.operacoes.entity.pk.ParticipacaoOpPK;
import com.guilda.aventureiros.operacoes.repository.*;
import com.guilda.aventureiros.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(2)
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final OrganizacaoRepository orgRepo;
    private final UsuarioRepository usuarioRepo;
    private final AventureiroRepository aventureiroRepo;
    private final MissaoRepository missaoRepo;
    private final ParticipacaoMissaoRepository participacaoRepo;
    private final AventureiroOpRepository aventureiroOpRepo;
    private final MissaoOpRepository missaoOpRepo;
    private final ParticipacaoOpRepository participacaoOpRepo;

    public DataInitializer(OrganizacaoRepository orgRepo, UsuarioRepository usuarioRepo,
                           AventureiroRepository aventureiroRepo, MissaoRepository missaoRepo,
                           ParticipacaoMissaoRepository participacaoRepo,
                           AventureiroOpRepository aventureiroOpRepo, MissaoOpRepository missaoOpRepo,
                           ParticipacaoOpRepository participacaoOpRepo) {
        this.orgRepo = orgRepo; this.usuarioRepo = usuarioRepo;
        this.aventureiroRepo = aventureiroRepo; this.missaoRepo = missaoRepo;
        this.participacaoRepo = participacaoRepo;
        this.aventureiroOpRepo = aventureiroOpRepo; this.missaoOpRepo = missaoOpRepo;
        this.participacaoOpRepo = participacaoOpRepo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Organizacao> orgs = orgRepo.findAll();
        List<Usuario> usuarios = usuarioRepo.findAll();
        if (orgs.isEmpty() || usuarios.isEmpty()) {
            log.warn("Schema audit sem dados. Verifique o container Docker do professor.");
            return;
        }
        Organizacao org = orgs.get(0);
        Usuario usuario = usuarios.get(0);

        if (aventureiroRepo.count() == 0) {
            popularAventura(org, usuario);
            log.info("Schema aventura populado.");
        }
        if (aventureiroOpRepo.count() == 0) {
            popularOperacoes(org.getId(), usuario.getId());
            log.info("Schema operacoes populado.");
        }
    }

    private void popularAventura(Organizacao org, Usuario usuario) {
        String[][] av = {
            {"Aldric Forjamarte","GUERREIRO","10","true", "Rex",       "LOBO",            "90"},
            {"Brenna Ventoveloz","ARQUEIRO", "8", "true", "Sombra",    "CORUJA",          "75"},
            {"Caius Pedra",      "GUERREIRO","15","true", null,null,null},
            {"Daria Chamas",     "MAGO",     "12","true", "Cinzas",    "DRAGAO_MINIATURA","88"},
            {"Edwyn Sussurro",   "LADINO",   "9", "true", null,null,null},
            {"Fira Cura",        "CLERIGO",  "11","true", "Luz",       "CORUJA",          "95"},
            {"Gareth Trovão",    "GUERREIRO","20","false",null,null,null},
            {"Hilda Gélida",     "MAGO",     "14","true", "Neblina",   "GOLEM",           "60"},
            {"Ivon Sombra",      "LADINO",   "7", "true", null,null,null},
            {"Joren Escudo",     "GUERREIRO","13","true", "Granito",   "GOLEM",           "82"},
            {"Kaela Estrela",    "ARQUEIRO", "6", "true", "Vento",     "LOBO",            "70"},
            {"Lorcan Maldição",  "MAGO",     "18","false","Trevas",    "DRAGAO_MINIATURA","45"},
            {"Mira Folha",       "CLERIGO",  "5", "true", null,null,null},
            {"Nolan Ferro",      "GUERREIRO","16","true", "Aço",       "GOLEM",           "78"},
            {"Oryn Veneno",      "LADINO",   "10","true", null,null,null},
            {"Petra Chão",       "GUERREIRO","8", "true", "Rocha",     "LOBO",            "65"},
            {"Quinn Névoa",      "MAGO",     "11","false",null,null,null},
            {"Riven Corte",      "LADINO",   "14","true", "Lâmina",    "CORUJA",          "88"},
            {"Sable Noite",      "ARQUEIRO", "9", "true", null,null,null},
            {"Thorn Espinho",    "GUERREIRO","12","true", "Garras",    "LOBO",            "72"},
            {"Ulric Gelo",       "MAGO",     "17","true", "Cristal",   "DRAGAO_MINIATURA","91"},
            {"Vera Canto",       "CLERIGO",  "7", "true", null,null,null},
            {"Wren Flecha",      "ARQUEIRO", "10","true", "Pluma",     "CORUJA",          "68"},
            {"Xara Arcana",      "MAGO",     "13","false",null,null,null},
            {"Yael Fogo",        "CLERIGO",  "15","true", "Brasa",     "DRAGAO_MINIATURA","85"},
        };
        List<Aventureiro> lista = new ArrayList<>();
        for (String[] d : av) {
            Aventureiro a = new Aventureiro();
            a.setOrganizacao(org); a.setUsuario(usuario);
            a.setNome(d[0]); a.setClasse(ClasseAventureiro.valueOf(d[1]));
            a.setNivel(Integer.parseInt(d[2])); a.setAtivo(Boolean.parseBoolean(d[3]));
            a = aventureiroRepo.save(a);
            if (d[4] != null) {
                Companheiro c = new Companheiro();
                c.setAventureiro(a); c.setNome(d[4]);
                c.setEspecie(EspecieCompanheiro.valueOf(d[5])); c.setLealdade(Integer.parseInt(d[6]));
                a.setCompanheiro(c); aventureiroRepo.save(a);
            }
            lista.add(a);
        }
        String[][] ms = {
            {"Caverna das Sombras",     "ALTO",   "CONCLUIDA"},
            {"Torre do Mago Louco",     "EXTREMO","CONCLUIDA"},
            {"Floresta Amaldiçoada",    "MEDIO",  "CONCLUIDA"},
            {"Porto dos Piratas",       "BAIXO",  "CONCLUIDA"},
            {"Castelo do Barão Sombrio","EXTREMO","EM_ANDAMENTO"},
            {"Minas de Cristal Negro",  "ALTO",   "EM_ANDAMENTO"},
            {"Ruínas da Antiga Capital","MEDIO",  "PLANEJADA"},
            {"Templo do Deus Esquecido","EXTREMO","PLANEJADA"},
        };
        List<Missao> missoes = new ArrayList<>();
        for (String[] d : ms) {
            Missao m = new Missao();
            m.setOrganizacao(org); m.setTitulo(d[0]);
            m.setNivelPerigo(NivelPerigo.valueOf(d[1])); m.setStatus(StatusMissao.valueOf(d[2]));
            missoes.add(missaoRepo.save(m));
        }
        PapelMissao[] papeis = PapelMissao.values();
        BigDecimal[] rec = {BigDecimal.valueOf(500),BigDecimal.valueOf(350),BigDecimal.valueOf(200),BigDecimal.valueOf(100)};
        for (int i = 0; i < 6; i++) {
            Missao missao = missoes.get(i);
            for (int j = 0; j < 4; j++) {
                Aventureiro a = lista.get((i * 4 + j) % lista.size());
                if (!a.getAtivo()) continue;
                var pk = new ParticipacaoMissaoPK(missao.getId(), a.getId());
                if (participacaoRepo.existsById(pk)) continue;
                ParticipacaoMissao p = new ParticipacaoMissao();
                p.setMissao(missao); p.setAventureiro(a);
                p.setPapel(papeis[j % papeis.length]); p.setRecompensaOuro(rec[j % rec.length]);
                p.setDestaque(j == 0); participacaoRepo.save(p);
            }
        }
    }

    private void popularOperacoes(Long orgId, Long usuarioId) {
        String[][] av = {
            {"Kira Selvagem",  "ARQUEIRO", "11","true"},
            {"Leif Eterno",    "GUERREIRO","20","true"},
            {"Maren Cicatriz", "LADINO",   "13","true"},
            {"Nyx Abismo",     "MAGO",     "15","false"},
            {"Orin Marés",     "CLERIGO",  "9", "true"},
            {"Pax Calma",      "CLERIGO",  "6", "true"},
            {"Rae Cinza",      "ARQUEIRO", "8", "true"},
            {"Soren Fardo",    "GUERREIRO","12","true"},
            {"Tav Errante",    "LADINO",   "7", "true"},
            {"Uma Ventura",    "CLERIGO",  "11","true"},
            {"Vex Caos",       "MAGO",     "14","false"},
            {"Willa Flora",    "CLERIGO",  "8", "true"},
            {"Xion Veloz",     "ARQUEIRO", "13","true"},
            {"Yuna Estrela",   "MAGO",     "10","true"},
            {"Zeph Trovão",    "GUERREIRO","16","true"},
        };
        String[][] comps = {
            {"Fang",      "LOBO",            "80"}, {null,null,null}, {null,null,null},
            {"Víbora",    "LOBO",            "62"}, {null,null,null},
            {"Sereno",    "CORUJA",          "97"}, {null,null,null},
            {"Seta",      "CORUJA",          "71"}, {null,null,null},
            {"Astro",     "DRAGAO_MINIATURA","79"}, {null,null,null},
            {"Primavera", "CORUJA",          "86"}, {null,null,null},
            {"Brasa",     "DRAGAO_MINIATURA","85"}, {null,null,null},
        };
        List<AventureiroOp> lista = new ArrayList<>();
        for (int i = 0; i < av.length; i++) {
            String[] d = av[i];
            AventureiroOp a = new AventureiroOp();
            a.setOrganizacaoId(orgId); a.setUsuarioCadastroId(usuarioId);
            a.setNome(d[0]); a.setClasse(d[1]);
            a.setNivel(Integer.parseInt(d[2])); a.setAtivo(Boolean.parseBoolean(d[3]));
            a = aventureiroOpRepo.save(a);
            if (comps[i][0] != null) {
                CompanheiroOp c = new CompanheiroOp();
                c.setAventureiro(a); c.setNome(comps[i][0]);
                c.setEspecie(comps[i][1]); c.setIndiceLealdade(Integer.parseInt(comps[i][2]));
                a.setCompanheiro(c); aventureiroOpRepo.save(a);
            }
            lista.add(a);
        }
        String[][] ms = {
            {"Operação Aurora Negra",    "EXTREMO","CONCLUIDA",   "-45","-30"},
            {"Resgate nas Catacumbas",   "ALTO",   "CONCLUIDA",   "-30","-15"},
            {"Infiltração no Porto",     "MEDIO",  "CONCLUIDA",   "-20","-10"},
            {"Patrulha das Fronteiras",  "BAIXO",  "CONCLUIDA",   "-10","-5"},
            {"Cerco ao Castelo Cinzento","EXTREMO","EM_ANDAMENTO", "-7", null},
            {"Exploração da Floresta",   "MEDIO",  "EM_ANDAMENTO", "-3", null},
            {"Caça ao Dragão",           "EXTREMO","PLANEJADA",    null, null},
            {"Proteção da Caravana",     "BAIXO",  "PLANEJADA",    null, null},
        };
        List<MissaoOp> missoes = new ArrayList<>();
        for (String[] d : ms) {
            MissaoOp m = new MissaoOp();
            m.setOrganizacaoId(orgId); m.setTitulo(d[0]);
            m.setNivelPerigo(d[1]); m.setStatus(d[2]);
            if (d[3] != null) m.setDataInicio(LocalDateTime.now().plusDays(Long.parseLong(d[3])));
            if (d[4] != null) m.setDataFim(LocalDateTime.now().plusDays(Long.parseLong(d[4])));
            missoes.add(missaoOpRepo.save(m));
        }
        String[] papeis = {"LIDER","SUPORTE","EXPLORADOR","GUARDA","CURANDEIRO"};
        BigDecimal[] rec = {BigDecimal.valueOf(600),BigDecimal.valueOf(400),BigDecimal.valueOf(250),BigDecimal.valueOf(100)};
        for (int i = 0; i < 6; i++) {
            MissaoOp missao = missoes.get(i);
            for (int j = 0; j < 3; j++) {
                AventureiroOp a = lista.get((i * 3 + j) % lista.size());
                if (!a.getAtivo()) continue;
                var pk = new ParticipacaoOpPK(missao.getId(), a.getId());
                if (participacaoOpRepo.existsById(pk)) continue;
                ParticipacaoMissaoOp p = new ParticipacaoMissaoOp();
                p.setMissao(missao); p.setAventureiro(a);
                p.setPapel(papeis[j % papeis.length]); p.setRecompensaOuro(rec[j % rec.length]);
                p.setDestaque(j == 0); participacaoOpRepo.save(p);
            }
        }
    }
}
