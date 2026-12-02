package br.edu.unifor.missaomarte.server;

import br.edu.unifor.missaomarte.server.repository.JogadorRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** API de ponta a ponta com H2 em memória (cada classe de teste começa com o banco vazio). */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:teste;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@DirtiesContext
class ApiTest {
    @Autowired MockMvc mvc;
    @Autowired JogadorRepository jogadores;
    private final ObjectMapper json = new ObjectMapper();

    private ResultActions post(String rota, String corpo, String token) throws Exception {
        var req = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(rota)
                .contentType(MediaType.APPLICATION_JSON).content(corpo);
        if (token != null) req.header("Authorization", "Bearer " + token);
        return mvc.perform(req);
    }

    private String cadastrar(String usuario, String senha) throws Exception {
        String corpo = post("/api/auth/cadastro", "{\"usuario\":\"" + usuario + "\",\"senha\":\"" + senha + "\"}", null)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(corpo).get("token").asText();
    }

    private static String partida(int pontos) {
        return "{\"pontos\":" + pontos + ",\"dificuldade\":\"MEDIO\",\"modo\":\"INFINITO\",\"resgatados\":10,"
                + "\"movimentos\":40,\"duracaoSegundos\":95}";
    }

    @Test
    void healthResponde() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void senhaFicaSoComoHashENuncaVoltaNaResposta() throws Exception {
        post("/api/auth/cadastro", "{\"usuario\":\"ana\",\"senha\":\"segredo123\"}", null)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario").value("ana"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(content().string(not(containsString("segredo123"))))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
        String hash = jogadores.findByUsuarioIgnoreCase("ana").orElseThrow().getSenhaHash();
        assertNotEquals("segredo123", hash);
        assertTrue(hash.startsWith("$2"), "BCrypt");
    }

    @Test
    void loginCertoDaTokenNovoESenhaErradaDa401() throws Exception {
        String primeiro = cadastrar("bia", "senha123");
        String corpo = post("/api/auth/login", "{\"usuario\":\"BIA\",\"senha\":\"senha123\"}", null)
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertNotEquals(primeiro, json.readTree(corpo).get("token").asText(), "cada login gera token novo");
        post("/api/auth/login", "{\"usuario\":\"bia\",\"senha\":\"errada\"}", null)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Usuário ou senha inválidos"));
    }

    @Test
    void cadastroRepetidoEDadosInvalidosSaoRecusados() throws Exception {
        cadastrar("caio", "senha123");
        post("/api/auth/cadastro", "{\"usuario\":\"Caio\",\"senha\":\"outra123\"}", null).andExpect(status().isConflict());
        post("/api/auth/cadastro", "{\"usuario\":\"x\",\"senha\":\"senha123\"}", null)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erro").isNotEmpty());
        post("/api/auth/cadastro", "{\"usuario\":\"com espaço\",\"senha\":\"senha123\"}", null).andExpect(status().isBadRequest());
        post("/api/auth/cadastro", "isso não é json", null)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erro").value("Corpo da requisição inválido"));
    }

    @Test
    void registrarPartidaExigeToken() throws Exception {
        post("/api/partidas", partida(50), null).andExpect(status().isUnauthorized());
        post("/api/partidas", partida(50), "token-inventado").andExpect(status().isUnauthorized());
        mvc.perform(get("/api/partidas/minhas")).andExpect(status().isUnauthorized());
    }

    @Test
    void partidaInvalidaEhRecusada() throws Exception {
        String token = cadastrar("duda", "senha123");
        post("/api/partidas", partida(0), token).andExpect(status().isBadRequest());
        post("/api/partidas", partida(50).replace("MEDIO", "IMPOSSIVEL"), token).andExpect(status().isBadRequest());
        post("/api/partidas", partida(50).replace("INFINITO", "TURBO"), token).andExpect(status().isBadRequest());
    }

    @Test
    void rankingEHistoricoFiltramPorModoEDificuldade() throws Exception {
        String gil = cadastrar("gil", "senha123");
        String classicoDificil = partida(70).replace("MEDIO", "DIFICIL").replace("INFINITO", "CLASSICO");
        String cacadaDificil = partida(99).replace("MEDIO", "DIFICIL").replace("INFINITO", "CACADA");
        post("/api/partidas", classicoDificil, gil).andExpect(status().isCreated());
        post("/api/partidas", cacadaDificil, gil).andExpect(status().isCreated());

        JsonNode classico = json.readTree(mvc.perform(get("/api/ranking").param("modo", "CLASSICO").param("dificuldade", "DIFICIL"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertEquals(1, classico.size(), "a partida da Caçada não entra no ranking do Clássico");
        assertEquals(70, classico.get(0).get("pontos").asInt());
        assertEquals("CLASSICO", classico.get(0).get("modo").asText());

        JsonNode historico = json.readTree(mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer " + gil)
                        .param("modo", "CACADA").param("dificuldade", "DIFICIL"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertEquals(1, historico.size());
        assertEquals(99, historico.get(0).get("pontos").asInt());
    }

    @Test
    void historicoEhDoJogadorERankingGlobalJuntaTodosOrdenado() throws Exception {
        String eva = cadastrar("eva", "senha123");
        String fabio = cadastrar("fabio", "senha123");
        post("/api/partidas", partida(30), eva).andExpect(status().isCreated()).andExpect(jsonPath("$.piloto").value("eva"));
        post("/api/partidas", partida(90), fabio).andExpect(status().isCreated());
        post("/api/partidas", partida(60), eva).andExpect(status().isCreated());

        String minhas = mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer " + eva))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode lista = json.readTree(minhas);
        assertEquals(2, lista.size(), "só as partidas da eva");
        lista.forEach(p -> assertEquals("eva", p.get("piloto").asText()));

        String ranking = mvc.perform(get("/api/ranking")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode top = json.readTree(ranking);
        assertTrue(top.size() >= 3);
        for (int i = 1; i < top.size(); i++) {
            assertTrue(top.get(i - 1).get("pontos").asInt() >= top.get(i).get("pontos").asInt(), "ordem decrescente");
        }
        assertFalse(ranking.contains("senha"), "ranking não expõe dados de login");
        assertFalse(ranking.contains("token"));
    }
}
