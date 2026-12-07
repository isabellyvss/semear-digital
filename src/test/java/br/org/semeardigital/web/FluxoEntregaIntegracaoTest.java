package br.org.semeardigital.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração: sobem a aplicação com banco H2 e os dados fictícios do data.sql
 * e percorrem a API real (controller -> service -> repository -> banco).
 * Cada teste é desfeito ao final (@Transactional), para não afetar os outros.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxoEntregaIntegracaoTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private long idDaFamilia(String termo) throws Exception {
        String resposta = mvc.perform(get("/api/familias").param("busca", termo))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode lista = json.readTree(resposta);
        return lista.get(0).get("id").asLong();
    }

    private String corpoEntrega(long familiaId) {
        return "{\"familiaId\": " + familiaId + "}";
    }

    @Test
    @WithMockUser(username = "voluntario", roles = "VOLUNTARIO")
    void registraEntregaEBloqueiaSegundaNoMesmoMes() throws Exception {
        long id = idDaFamilia("Maria Aparecida");

        mvc.perform(post("/api/entregas").contentType(MediaType.APPLICATION_JSON).content(corpoEntrega(id)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.familia").value("Maria Aparecida Souza"))
                .andExpect(jsonPath("$.itensBaixados", hasSize(5)));

        mvc.perform(post("/api/entregas").contentType(MediaType.APPLICATION_JSON).content(corpoEntrega(id)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem", containsString("já retirou")));
    }

    @Test
    @WithMockUser(username = "voluntario", roles = "VOLUNTARIO")
    void buscaMostraStatusDoMesDepoisDaEntrega() throws Exception {
        long id = idDaFamilia("Marcos");
        mvc.perform(post("/api/entregas").contentType(MediaType.APPLICATION_JSON).content(corpoEntrega(id)))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/familias").param("busca", "Marcos"))
                .andExpect(jsonPath("$[0].disponivel").value(false))
                .andExpect(jsonPath("$[0].telefone").value("(11) 9****-7712"))
                .andExpect(jsonPath("$[0].bairro").value("Jd. Cristiane"));
    }

    @Test
    @WithMockUser(username = "voluntario", roles = "VOLUNTARIO")
    void buscaPelosUltimosDigitosDoTelefone() throws Exception {
        mvc.perform(get("/api/familias").param("busca", "0387"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nomeResponsavel").value("Mariana Lopes"));
    }

    @Test
    @WithMockUser(username = "voluntario", roles = "VOLUNTARIO")
    void geraAlertaQuandoOleoFicaAbaixoDoMinimo() throws Exception {
        // Óleo começa com 11 unidades e mínimo 10: a segunda cesta deixa 9 e dispara o alerta.
        mvc.perform(post("/api/entregas").contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEntrega(idDaFamilia("Maria Aparecida"))))
                .andExpect(jsonPath("$.alertas", hasSize(0)));
        mvc.perform(post("/api/entregas").contentType(MediaType.APPLICATION_JSON)
                        .content(corpoEntrega(idDaFamilia("Mariana"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.alertas[0].nome").value("Óleo"));
    }

    @Test
    @WithMockUser(username = "voluntario", roles = "VOLUNTARIO")
    void buscaComTentativaDeInjecaoSqlRetornaListaVazia() throws Exception {
        mvc.perform(get("/api/familias").param("busca", "' OR '1'='1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser(username = "coordenacao", roles = "COORDENACAO")
    void recusaCadastroComScriptNoNome() throws Exception {
        String corpo = """
                {"nomeResponsavel": "<script>alert(1)</script>", "telefone": "11911112222",
                 "endereco": "Rua B, 2", "qtdMoradores": 2, "consentimentoLgpd": true}
                """;
        mvc.perform(post("/api/familias").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Verifique os dados informados."));
    }

    @Test
    @WithMockUser(username = "coordenacao", roles = "COORDENACAO")
    void coordenacaoRegistraEntradaDeDoacao() throws Exception {
        mvc.perform(get("/api/itens")).andExpect(status().isOk());
        mvc.perform(post("/api/itens/1/entradas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\": 10, \"origem\": \"Mercado do bairro\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Arroz"))
                .andExpect(jsonPath("$.saldoAtual").value(210.0));
    }

    @Test
    @WithMockUser(username = "voluntario", roles = "VOLUNTARIO")
    void voluntarioNaoPodeRegistrarEntradaDeEstoque() throws Exception {
        mvc.perform(post("/api/itens/1/entradas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\": 10}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void requisicaoSemLoginRetorna401() throws Exception {
        mvc.perform(get("/api/familias").param("busca", "Maria"))
                .andExpect(status().isUnauthorized());
    }
}
