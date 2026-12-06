package br.com.projeto2.ataque;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ataques")
public class AtaqueController {

    private final AtaqueService service;

    public AtaqueController(AtaqueService service) {
        this.service = service;
    }

    @GetMapping("/primeiro")
    public AtaqueResumoResponse primeiroRegistro() {
        return service.primeiroRegistro();
    }

    @GetMapping
    public AtaquePaginaResponse<AtaqueResumoResponse> listar(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return AtaquePaginaResponse.from(service.listar(pageable));
    }

    @GetMapping("/busca")
    public AtaquePaginaResponse<AtaqueConsultaResponse> buscar(
            @ModelAttribute AtaqueFiltro filtro,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return AtaquePaginaResponse.from(service.buscar(filtro, pageable));
    }

    @GetMapping("/estatisticas/por-tipo")
    public List<AtaqueEstatisticaResponse> estatisticasPorTipo() {
        return service.estatisticasPorTipo();
    }

    @GetMapping("/{id}")
    public AtaqueResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<AtaqueResponse> criar(@Valid @RequestBody AtaqueRequest request) {
        AtaqueResponse criado = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    public AtaqueResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtaqueRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluirLogicamente(id);
        return ResponseEntity.noContent().build();
    }
}
