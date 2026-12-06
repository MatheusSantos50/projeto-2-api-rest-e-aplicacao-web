package br.com.projeto2.ataque;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AtaqueResponse(
        Long id,
        LocalDateTime timestamp,
        String sourceIpAddress,
        String destinationIpAddress,
        Integer sourcePort,
        Integer destinationPort,
        String protocol,
        Integer packetLength,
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

    public static AtaqueResponse from(AtaqueCibernetico ataque) {
        return new AtaqueResponse(
                ataque.getId(),
                ataque.getTimestamp(),
                ataque.getSourceIpAddress(),
                ataque.getDestinationIpAddress(),
                ataque.getSourcePort(),
                ataque.getDestinationPort(),
                ataque.getProtocol(),
                ataque.getPacketLength(),
                ataque.getPacketType(),
                ataque.getTrafficType(),
                ataque.getPayloadData(),
                ataque.getMalwareIndicators(),
                ataque.getAnomalyScores(),
                ataque.getAlertsWarnings(),
                ataque.getAttackType(),
                ataque.getAttackSignature(),
                ataque.getActionTaken(),
                ataque.getSeverityLevel(),
                ataque.getUserInformation(),
                ataque.getDeviceInformation(),
                ataque.getNetworkSegment(),
                ataque.getGeoLocationData(),
                ataque.getProxyInformation(),
                ataque.getFirewallLogs(),
                ataque.getIdsIpsAlerts(),
                ataque.getLogSource());
    }
}
