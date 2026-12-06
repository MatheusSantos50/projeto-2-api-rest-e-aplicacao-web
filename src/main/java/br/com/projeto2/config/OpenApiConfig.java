package br.com.projeto2.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI projeto2OpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Projeto 2 — API de ataques cibernéticos")
                        .version("1.0.0")
                        .description("API para consultar e gerenciar os dados importados pelo Projeto 1. "
                                + "As operações de leitura aceitam os papéis USER e ADMIN; "
                                + "as operações de escrita exigem ADMIN."))
                .components(new Components().addSecuritySchemes("basicAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")));
    }
}
