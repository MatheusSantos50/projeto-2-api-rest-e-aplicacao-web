package br.com.projeto2.relatorio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

@Service
public class RelatorioAssincronoService {

    private static final Logger logger = LoggerFactory.getLogger(RelatorioAssincronoService.class);

    private final RelatorioCsvGenerator generator;
    private final Executor executor;
    private final ConcurrentHashMap<UUID, RelatorioJob> jobs = new ConcurrentHashMap<>();

    public RelatorioAssincronoService(
            RelatorioCsvGenerator generator,
            @Qualifier("relatorioExecutor") Executor executor) {
        this.generator = generator;
        this.executor = executor;
    }

    public RelatorioStatusResponse solicitar() {
        RelatorioJob job = new RelatorioJob(UUID.randomUUID());
        jobs.put(job.id(), job);
        try {
            CompletableFuture.supplyAsync(() -> generator.gerar(job.id()), executor)
                    .whenComplete((arquivo, erro) -> concluir(job, arquivo, erro));
        } catch (RejectedExecutionException exception) {
            jobs.remove(job.id());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "A fila de relatórios está cheia. Tente novamente.");
        }
        return job.resposta();
    }

    public RelatorioStatusResponse consultar(UUID id) {
        return localizar(id).resposta();
    }

    public Path arquivoPronto(UUID id) {
        RelatorioJob job = localizar(id);
        return switch (job.estado()) {
            case PROCESSANDO -> throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "O relatório ainda está sendo gerado.");
            case FALHOU -> throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "O relatório não pôde ser gerado.");
            case CONCLUIDO -> job.arquivo();
        };
    }

    private RelatorioJob localizar(UUID id) {
        RelatorioJob job = jobs.get(id);
        if (job == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Relatório não encontrado.");
        }
        return job;
    }

    private void concluir(RelatorioJob job, Path arquivo, Throwable erro) {
        if (erro == null) {
            job.concluir(arquivo);
        } else {
            logger.error("Falha ao gerar o relatório {}", job.id(), erro);
            job.falhar();
        }
    }
}
