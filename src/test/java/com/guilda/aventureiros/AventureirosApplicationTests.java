package com.guilda.aventureiros;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guilda.aventureiros.dto.request.AtualizarAventureiro;
import com.guilda.aventureiros.dto.request.DefinirCompanheiro;
import com.guilda.aventureiros.dto.request.RegistrarAventureiro;
import com.guilda.aventureiros.model.enums.Classe;
import com.guilda.aventureiros.model.enums.Especie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Testes de Integração — TP1 em memória")
class AventureirosApplicationTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper mapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /aventureiros → 201 Created")
    void registrar_sucesso() throws Exception {
        var req = new RegistrarAventureiro("Aldric", Classe.GUERREIRO, 5);
        mockMvc.perform(post("/aventureiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Aldric"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /aventureiros → 200 com headers de paginação")
    void listar_sucesso() throws Exception {
        mockMvc.perform(get("/aventureiros?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Total-Count"))
                .andExpect(header().exists("X-Page"))
                .andExpect(header().exists("X-Size"))
                .andExpect(header().exists("X-Total-Pages"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /aventureiros/99999 → 404")
    void consultar_naoEncontrado() throws Exception {
        mockMvc.perform(get("/aventureiros/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Recurso não encontrado"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /aventureiros/{id} → 200 com dados atualizados")
    void atualizar_sucesso() throws Exception {
        var criar = new RegistrarAventureiro("Brenna", Classe.ARQUEIRO, 3);
        String body = mockMvc.perform(post("/aventureiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(criar)))
                .andReturn().getResponse().getContentAsString();
        Long id = mapper.readTree(body).get("id").asLong();

        var req = new AtualizarAventureiro("Brenna Atualizada", Classe.LADINO, 8);
        mockMvc.perform(put("/aventureiros/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Brenna Atualizada"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PATCH /aventureiros/{id}/encerrar → ativo = false")
    void encerrar_sucesso() throws Exception {
        var criar = new RegistrarAventureiro("Caius", Classe.GUERREIRO, 5);
        String body = mockMvc.perform(post("/aventureiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(criar)))
                .andReturn().getResponse().getContentAsString();
        Long id = mapper.readTree(body).get("id").asLong();

        mockMvc.perform(patch("/aventureiros/" + id + "/encerrar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /aventureiros/{id}/companheiro → define companheiro")
    void definirCompanheiro_sucesso() throws Exception {
        var criar = new RegistrarAventureiro("Daria", Classe.MAGO, 7);
        String body = mockMvc.perform(post("/aventureiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(criar)))
                .andReturn().getResponse().getContentAsString();
        Long id = mapper.readTree(body).get("id").asLong();

        var req = new DefinirCompanheiro("Rex", Especie.LOBO, 85);
        mockMvc.perform(put("/aventureiros/" + id + "/companheiro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companheiro.nome").value("Rex"));
    }

    @Test
    @DisplayName("GET sem autenticação → 401")
    void semAutenticacao_retorna401() throws Exception {
        mockMvc.perform(get("/aventureiros"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST sem role ADMIN → 403")
    void semAdmin_retorna403() throws Exception {
        var req = new RegistrarAventureiro("Teste", Classe.LADINO, 1);
        mockMvc.perform(post("/aventureiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }
}
