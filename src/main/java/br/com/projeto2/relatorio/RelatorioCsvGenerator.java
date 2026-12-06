package br.com.projeto2.relatorio;

import br.com.projeto2.ataque.AtaqueCiberneticoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RelatorioCsvGenerator {

    private static final int LOTE = 1000;
    private static final String[] CABECALHO = {
            "id", "timestamp", "source_ip_address", "destination_ip_address", "protocol",
            "attack_type", "severity_level", "action_taken", "network_segment", "anomaly_scores"
    };

    private final AtaqueCiberneticoRepository repository;
    private final Path diretorio;

    public RelatorioCsvGenerator(
            AtaqueCiberneticoRepository repository,
            @Value("${app.reports.directory:target/reports}") String diretorio) {
        this.repository = repository;
        this.diretorio = Path.of(diretorio);
    }

    public Path gerar(UUID id) {
        Path arquivo = diretorio.resolve("ataques-" + id + ".csv");
        try {
            Files.createDirectories(diretorio);
            try (BufferedWriter writer = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
                escreverLinha(writer, (Object[]) CABECALHO);
                int numeroPagina = 0;
                Slice<AtaqueRelatorioLinha> pagina;
                do {
                    var pageable = PageRequest.of(
                            numeroPagina++, LOTE, Sort.by(Sort.Direction.ASC, "id"));
                    pagina = repository.buscarLinhasRelatorio(pageable);
                    for (AtaqueRelatorioLinha linha : pagina.getContent()) {
                        escreverRegistro(writer, linha);
                    }
                } while (pagina.hasNext());
            }
            return arquivo;
        } catch (IOException | RuntimeException exception) {
            try {
                Files.deleteIfExists(arquivo);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            if (exception instanceof IOException ioException) {
                throw new UncheckedIOException("Falha ao gravar o relatório CSV.", ioException);
            }
            if (exception instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Falha ao gerar o relatório CSV.", exception);
        }
    }

    private void escreverRegistro(BufferedWriter writer, AtaqueRelatorioLinha linha) throws IOException {
        escreverLinha(writer,
                linha.id(),
                linha.timestamp(),
                linha.sourceIpAddress(),
                linha.destinationIpAddress(),
                linha.protocol(),
                linha.attackType(),
                linha.severityLevel(),
                linha.actionTaken(),
                linha.networkSegment(),
                linha.anomalyScores());
    }

    private void escreverLinha(BufferedWriter writer, Object... campos) throws IOException {
        for (int indice = 0; indice < campos.length; indice++) {
            if (indice > 0) {
                writer.write(',');
            }
            writer.write(escaparCsv(formatar(campos[indice])));
        }
        writer.write("\r\n");
    }

    private String formatar(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof LocalDateTime dataHora) {
            return dataHora.toString();
        }
        if (valor instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        return valor.toString();
    }

    private String escaparCsv(String valor) {
        if (valor.indexOf(',') >= 0 || valor.indexOf('"') >= 0
                || valor.indexOf('\r') >= 0 || valor.indexOf('\n') >= 0) {
            return '"' + valor.replace("\"", "\"\"") + '"';
        }
        return valor;
    }
}
