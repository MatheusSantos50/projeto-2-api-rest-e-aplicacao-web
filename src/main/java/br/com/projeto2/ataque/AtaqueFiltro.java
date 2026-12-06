package br.com.projeto2.ataque;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AtaqueFiltro(
        String attackType,
        String protocol,
        String severityLevel,
        String actionTaken,
        String sourceIpAddress,
        String destinationIpAddress,
        String networkSegment,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromTimestamp,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toTimestamp,
        BigDecimal minimumAnomalyScore,
        BigDecimal maximumAnomalyScore) {
}
