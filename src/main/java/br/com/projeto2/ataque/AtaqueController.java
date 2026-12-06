package br.com.projeto2.ataque;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ataques")
public class AtaqueController {

    private final AtaqueCiberneticoRepository repository;

    public AtaqueController(AtaqueCiberneticoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/primeiro")
    public AtaqueResumoResponse primeiroRegistro() {
        AtaqueCibernetico ataque = repository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nenhum ataque encontrado no banco de dados."));
        return AtaqueResumoResponse.from(ataque);
    }
}
