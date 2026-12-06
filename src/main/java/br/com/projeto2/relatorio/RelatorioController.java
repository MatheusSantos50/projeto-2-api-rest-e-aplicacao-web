package br.com.projeto2.relatorio;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.UUID;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioAssincronoService service;

    public RelatorioController(RelatorioAssincronoService service) {
        this.service = service;
    }

    @PostMapping("/ataques")
    public ResponseEntity<RelatorioStatusResponse> gerarRelatorio() {
        RelatorioStatusResponse relatorio = service.solicitar();
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/relatorios/{id}")
                .buildAndExpand(relatorio.id())
                .toUri();
        return ResponseEntity.accepted().location(location).body(relatorio);
    }

    @GetMapping("/{id}")
    public RelatorioStatusResponse consultar(@PathVariable UUID id) {
        return service.consultar(id);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> baixar(@PathVariable UUID id) {
        Path arquivo = service.arquivoPronto(id);
        String nomeArquivo = arquivo.getFileName().toString();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(nomeArquivo, StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(new FileSystemResource(arquivo));
    }
}
