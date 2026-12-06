package br.com.projeto2.relatorio;

import java.time.Instant;
import java.util.UUID;

public record RelatorioStatusResponse(
        UUID id,
        String status,
        Instant solicitadoEm,
        Instant finalizadoEm,
        String downloadUrl,
        String mensagem) {
}
