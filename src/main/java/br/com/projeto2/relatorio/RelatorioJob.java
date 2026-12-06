package br.com.projeto2.relatorio;

import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

final class RelatorioJob {

    enum Estado { PROCESSANDO, CONCLUIDO, FALHOU }

    private final UUID id;
    private final Instant solicitadoEm = Instant.now();
    private volatile Estado estado = Estado.PROCESSANDO;
    private volatile Instant finalizadoEm;
    private volatile Path arquivo;

    RelatorioJob(UUID id) {
        this.id = id;
    }

    UUID id() {
        return id;
    }

    void concluir(Path arquivo) {
        this.arquivo = arquivo;
        this.finalizadoEm = Instant.now();
        this.estado = Estado.CONCLUIDO;
    }

    void falhar() {
        this.finalizadoEm = Instant.now();
        this.estado = Estado.FALHOU;
    }

    Path arquivo() {
        return arquivo;
    }

    Estado estado() {
        return estado;
    }

    RelatorioStatusResponse resposta() {
        String downloadUrl = estado == Estado.CONCLUIDO
                ? "/api/relatorios/" + id + "/download"
                : null;
        String mensagem = switch (estado) {
            case PROCESSANDO -> "O relatório está sendo gerado.";
            case CONCLUIDO -> "O relatório está pronto para download.";
            case FALHOU -> "Não foi possível gerar o relatório.";
        };
        return new RelatorioStatusResponse(
                id,
                estado.name(),
                solicitadoEm,
                finalizadoEm,
                downloadUrl,
                mensagem);
    }
}
