package br.com.projeto2.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StatusController {

    @GetMapping("/status")
    public ApiStatus status() {
        return new ApiStatus("online", "Projeto 2 - API REST e Aplicação Web");
    }

    public record ApiStatus(String status, String projeto) {
    }
}
