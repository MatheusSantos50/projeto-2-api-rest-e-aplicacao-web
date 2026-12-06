package br.com.projeto2;

import br.com.projeto2.ataque.AtaqueCiberneticoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:projeto2test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "app.reports.directory=target/test-reports"
})
@AutoConfigureMockMvc
class ApiIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AtaqueCiberneticoRepository repository;

    @BeforeEach
    void limparBancoDeTeste() {
        repository.deleteAll();
    }

    @Test
    void statusDaApiEPublico() throws Exception {
        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"));
    }

    @Test
    void documentacaoOpenApiEPublicaEDeclaraBasicAuth() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"))
                .andExpect(jsonPath("$.paths['/api/ataques'].post").exists())
                .andExpect(jsonPath("$.paths['/api/ataques'].post.security[0].basicAuth").exists());
    }

    @Test
    void mensagensDaInterfaceRespeitamIdiomaSemAutenticacao() throws Exception {
        mockMvc.perform(get("/api/i18n/messages").header("Accept-Language", "en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['web.title']").value("Project 2 — REST API and Web Application"));
    }

    @Test
    void endpointProtegidoSemCredenciaisRetorna401Localizado() throws Exception {
        mockMvc.perform(get("/api/ataques").header("Accept-Language", "en"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"))
                .andExpect(jsonPath("$.message").value("Authentication is required."));
    }

    @Test
    void usuarioConsultaEAdministradorExecutaCrud() throws Exception {
        String location = mockMvc.perform(post("/api/ataques")
                        .header("Authorization", basic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAtaque("Malware")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        org.junit.jupiter.api.Assertions.assertNotNull(location);
        Long id = repository.findAll().get(0).getId();

        mockMvc.perform(get("/api/ataques/" + id)
                        .header("Authorization", basic("usuario", "usuario123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attackType").value("Malware"));

        mockMvc.perform(put("/api/ataques/" + id)
                        .header("Authorization", basic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAtaque("DDoS")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attackType").value("DDoS"));

        mockMvc.perform(delete("/api/ataques/" + id)
                        .header("Authorization", basic("admin", "admin123")))
                .andExpect(status().isNoContent());

        org.junit.jupiter.api.Assertions.assertTrue(repository.findByIdAndDeletedFalse(id).isEmpty());
        mockMvc.perform(get("/api/ataques/" + id)
                        .header("Authorization", basic("usuario", "usuario123")))
                .andExpect(status().isNotFound());
    }

    @Test
    void usuarioNaoPodeCriarAtaque() throws Exception {
        mockMvc.perform(post("/api/ataques")
                        .header("Authorization", basic("usuario", "usuario123"))
                        .header("Accept-Language", "pt-BR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAtaque("Malware")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Você não tem permissão para executar esta operação."));
    }

    private String corpoAtaque(String attackType) {
        return """
                {
                  "timestamp": "2025-11-10T10:12:45",
                  "sourceIpAddress": "192.0.2.10",
                  "destinationIpAddress": "198.51.100.20",
                  "sourcePort": 443,
                  "destinationPort": 53000,
                  "protocol": "TCP",
                  "packetLength": 1200,
                  "attackType": "%s"
                }
                """.formatted(attackType);
    }

    private String basic(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
