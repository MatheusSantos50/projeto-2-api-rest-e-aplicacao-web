package br.com.projeto2.ataque;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AtaqueConsultaResponse(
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

    public static AtaqueConsultaResponse from(AtaqueCibernetico ataque) {
        return new AtaqueConsultaResponse(
                ataque.getId(),
                ataque.getTimestamp(),
                ataque.getSourceIpAddress(),
                ataque.getDestinationIpAddress(),
                ataque.getProtocol(),
                ataque.getAttackType(),
                ataque.getSeverityLevel(),
                ataque.getActionTaken(),
                ataque.getNetworkSegment(),
                ataque.getAnomalyScores());
    }
}
