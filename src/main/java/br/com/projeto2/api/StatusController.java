package br.com.projeto2.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Status", description = "Verificação de disponibilidade da API.")
public class StatusController {

    @GetMapping("/status")
    @Operation(summary = "Verificar se a API está online")
    public ApiStatus status() {
        return new ApiStatus("online", "Projeto 2 - API REST e Aplicação Web");
    }

    public record ApiStatus(String status, String projeto) {
    }
}
