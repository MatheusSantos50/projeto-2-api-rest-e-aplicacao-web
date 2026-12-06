package br.com.projeto2.ataque;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Ataques", description = "Consulta e gerenciamento de registros de ataques cibernéticos.")
@SecurityRequirement(name = "basicAuth")
public class AtaqueController {

    private final AtaqueService service;

    public AtaqueController(AtaqueService service) {
        this.service = service;
    }

    @GetMapping("/primeiro")
    @Operation(summary = "Consultar o ataque ativo mais antigo")
    public AtaqueResumoResponse primeiroRegistro() {
        return service.primeiroRegistro();
    }

    @GetMapping
    @Operation(summary = "Listar ataques ativos com paginação")
    public AtaquePaginaResponse<AtaqueResumoResponse> listar(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return AtaquePaginaResponse.from(service.listar(pageable));
    }

    @GetMapping("/busca")
    @Operation(summary = "Buscar ataques usando filtros combinados")
    public AtaquePaginaResponse<AtaqueConsultaResponse> buscar(
            @ModelAttribute AtaqueFiltro filtro,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return AtaquePaginaResponse.from(service.buscar(filtro, pageable));
    }

    @GetMapping("/estatisticas/por-tipo")
    @Operation(summary = "Consultar totais por tipo de ataque")
    public List<AtaqueEstatisticaResponse> estatisticasPorTipo() {
        return service.estatisticasPorTipo();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar um ataque pelo identificador")
    public AtaqueResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastrar um ataque", description = "Exige o papel ADMIN.")
    public ResponseEntity<AtaqueResponse> criar(@Valid @RequestBody AtaqueRequest request) {
        AtaqueResponse criado = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um ataque", description = "Exige o papel ADMIN.")
    public AtaqueResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtaqueRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir logicamente um ataque", description = "Exige o papel ADMIN.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluirLogicamente(id);
        return ResponseEntity.noContent().build();
    }
}
