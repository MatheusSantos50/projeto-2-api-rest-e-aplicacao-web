package br.com.projeto2.ataque;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AtaqueRequest(
        @NotNull(message = "{validation.required}") LocalDateTime timestamp,
        @NotBlank(message = "{validation.required}") String sourceIpAddress,
        @NotBlank(message = "{validation.required}") String destinationIpAddress,
        @NotNull(message = "{validation.required}") Integer sourcePort,
        @NotNull(message = "{validation.required}") Integer destinationPort,
        @NotBlank(message = "{validation.required}") String protocol,
        @NotNull(message = "{validation.required}") Integer packetLength,
        String packetType,
        String trafficType,
        String payloadData,
        String malwareIndicators,
        BigDecimal anomalyScores,
        String alertsWarnings,
        String attackType,
        String attackSignature,
        String actionTaken,
        String severityLevel,
        String userInformation,
        String deviceInformation,
        String networkSegment,
        String geoLocationData,
        String proxyInformation,
        String firewallLogs,
        String idsIpsAlerts,
        String logSource) {
}
