package br.com.projeto2.relatorio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AtaqueRelatorioLinha(
        Long id,
        LocalDateTime timestamp,
        String sourceIpAddress,
        String destinationIpAddress,
        String protocol,
        String attackType,
        String severityLevel,
        String actionTaken,
        String networkSegment,
        BigDecimal anomalyScores) {
}
