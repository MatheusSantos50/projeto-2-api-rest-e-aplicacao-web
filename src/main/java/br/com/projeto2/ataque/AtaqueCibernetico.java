package br.com.projeto2.ataque;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Registro do dataset Cyber Security Attacks, composto por 25 colunas do CSV. */
@Entity
@Table(name = "ataque_cibernetico")
public class AtaqueCibernetico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "event_timestamp", nullable = false)
    private LocalDateTime timestamp;
    @Column(name = "source_ip_address", nullable = false, length = 45)
    private String sourceIpAddress;
    @Column(name = "destination_ip_address", nullable = false, length = 45)
    private String destinationIpAddress;
    @Column(name = "source_port", nullable = false)
    private Integer sourcePort;
    @Column(name = "destination_port", nullable = false)
    private Integer destinationPort;
    @Column(name = "protocol", nullable = false, length = 32)
    private String protocol;
    @Column(name = "packet_length", nullable = false)
    private Integer packetLength;
    @Column(name = "packet_type", length = 32)
    private String packetType;
    @Column(name = "traffic_type", length = 32)
    private String trafficType;
    @Column(name = "payload_data", columnDefinition = "TEXT")
    private String payloadData;
    @Column(name = "malware_indicators", columnDefinition = "TEXT")
    private String malwareIndicators;
    @Column(name = "anomaly_scores", precision = 12, scale = 4)
    private BigDecimal anomalyScores;
    @Column(name = "alerts_warnings", columnDefinition = "TEXT")
    private String alertsWarnings;
    @Column(name = "attack_type", length = 32)
    private String attackType;
    @Column(name = "attack_signature", columnDefinition = "TEXT")
    private String attackSignature;
    @Column(name = "action_taken", length = 32)
    private String actionTaken;
    @Column(name = "severity_level", length = 32)
    private String severityLevel;
    @Column(name = "user_information", columnDefinition = "TEXT")
    private String userInformation;
    @Column(name = "device_information", columnDefinition = "TEXT")
    private String deviceInformation;
    @Column(name = "network_segment", length = 100)
    private String networkSegment;
    @Column(name = "geo_location_data", columnDefinition = "TEXT")
    private String geoLocationData;
    @Column(name = "proxy_information", length = 45)
    private String proxyInformation;
    @Column(name = "firewall_logs", columnDefinition = "TEXT")
    private String firewallLogs;
    @Column(name = "ids_ips_alerts", columnDefinition = "TEXT")
    private String idsIpsAlerts;
    @Column(name = "log_source", length = 100)
    private String logSource;
    @Column(name = "csv_fingerprint", unique = true, length = 64)
    private String csvFingerprint;
    @Column(name = "deleted", nullable = false)
    private boolean deleted;

    public AtaqueCibernetico() { }

    public AtaqueCibernetico(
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
        this.timestamp = timestamp;
        this.sourceIpAddress = sourceIpAddress;
        this.destinationIpAddress = destinationIpAddress;
        this.sourcePort = sourcePort;
        this.destinationPort = destinationPort;
        this.protocol = protocol;
        this.packetLength = packetLength;
        this.packetType = packetType;
        this.trafficType = trafficType;
        this.payloadData = payloadData;
        this.malwareIndicators = malwareIndicators;
        this.anomalyScores = anomalyScores;
        this.alertsWarnings = alertsWarnings;
        this.attackType = attackType;
        this.attackSignature = attackSignature;
        this.actionTaken = actionTaken;
        this.severityLevel = severityLevel;
        this.userInformation = userInformation;
        this.deviceInformation = deviceInformation;
        this.networkSegment = networkSegment;
        this.geoLocationData = geoLocationData;
        this.proxyInformation = proxyInformation;
        this.firewallLogs = firewallLogs;
        this.idsIpsAlerts = idsIpsAlerts;
        this.logSource = logSource;
    }

    public Long getId() { return id; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getSourceIpAddress() { return sourceIpAddress; }
    public void setSourceIpAddress(String sourceIpAddress) { this.sourceIpAddress = sourceIpAddress; }

    public String getDestinationIpAddress() { return destinationIpAddress; }
    public void setDestinationIpAddress(String destinationIpAddress) { this.destinationIpAddress = destinationIpAddress; }

    public Integer getSourcePort() { return sourcePort; }
    public void setSourcePort(Integer sourcePort) { this.sourcePort = sourcePort; }

    public Integer getDestinationPort() { return destinationPort; }
    public void setDestinationPort(Integer destinationPort) { this.destinationPort = destinationPort; }

    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }

    public Integer getPacketLength() { return packetLength; }
    public void setPacketLength(Integer packetLength) { this.packetLength = packetLength; }

    public String getPacketType() { return packetType; }
    public void setPacketType(String packetType) { this.packetType = packetType; }

    public String getTrafficType() { return trafficType; }
    public void setTrafficType(String trafficType) { this.trafficType = trafficType; }

    public String getPayloadData() { return payloadData; }
    public void setPayloadData(String payloadData) { this.payloadData = payloadData; }

    public String getMalwareIndicators() { return malwareIndicators; }
    public void setMalwareIndicators(String malwareIndicators) { this.malwareIndicators = malwareIndicators; }

    public BigDecimal getAnomalyScores() { return anomalyScores; }
    public void setAnomalyScores(BigDecimal anomalyScores) { this.anomalyScores = anomalyScores; }

    public String getAlertsWarnings() { return alertsWarnings; }
    public void setAlertsWarnings(String alertsWarnings) { this.alertsWarnings = alertsWarnings; }

    public String getAttackType() { return attackType; }
    public void setAttackType(String attackType) { this.attackType = attackType; }

    public String getAttackSignature() { return attackSignature; }
    public void setAttackSignature(String attackSignature) { this.attackSignature = attackSignature; }

    public String getActionTaken() { return actionTaken; }
    public void setActionTaken(String actionTaken) { this.actionTaken = actionTaken; }

    public String getSeverityLevel() { return severityLevel; }
    public void setSeverityLevel(String severityLevel) { this.severityLevel = severityLevel; }

    public String getUserInformation() { return userInformation; }
    public void setUserInformation(String userInformation) { this.userInformation = userInformation; }

    public String getDeviceInformation() { return deviceInformation; }
    public void setDeviceInformation(String deviceInformation) { this.deviceInformation = deviceInformation; }

    public String getNetworkSegment() { return networkSegment; }
    public void setNetworkSegment(String networkSegment) { this.networkSegment = networkSegment; }

    public String getGeoLocationData() { return geoLocationData; }
    public void setGeoLocationData(String geoLocationData) { this.geoLocationData = geoLocationData; }

    public String getProxyInformation() { return proxyInformation; }
    public void setProxyInformation(String proxyInformation) { this.proxyInformation = proxyInformation; }

    public String getFirewallLogs() { return firewallLogs; }
    public void setFirewallLogs(String firewallLogs) { this.firewallLogs = firewallLogs; }

    public String getIdsIpsAlerts() { return idsIpsAlerts; }
    public void setIdsIpsAlerts(String idsIpsAlerts) { this.idsIpsAlerts = idsIpsAlerts; }

    public String getLogSource() { return logSource; }
    public void setLogSource(String logSource) { this.logSource = logSource; }

    public String getCsvFingerprint() { return csvFingerprint; }
    public void setCsvFingerprint(String csvFingerprint) { this.csvFingerprint = csvFingerprint; }

    public boolean isDeleted() { return deleted; }

    public void markDeleted() { this.deleted = true; }

    public void updateFrom(AtaqueRequest request) {
        this.timestamp = request.timestamp();
        this.sourceIpAddress = request.sourceIpAddress();
        this.destinationIpAddress = request.destinationIpAddress();
        this.sourcePort = request.sourcePort();
        this.destinationPort = request.destinationPort();
        this.protocol = request.protocol();
        this.packetLength = request.packetLength();
        this.packetType = request.packetType();
        this.trafficType = request.trafficType();
        this.payloadData = request.payloadData();
        this.malwareIndicators = request.malwareIndicators();
        this.anomalyScores = request.anomalyScores();
        this.alertsWarnings = request.alertsWarnings();
        this.attackType = request.attackType();
        this.attackSignature = request.attackSignature();
        this.actionTaken = request.actionTaken();
        this.severityLevel = request.severityLevel();
        this.userInformation = request.userInformation();
        this.deviceInformation = request.deviceInformation();
        this.networkSegment = request.networkSegment();
        this.geoLocationData = request.geoLocationData();
        this.proxyInformation = request.proxyInformation();
        this.firewallLogs = request.firewallLogs();
        this.idsIpsAlerts = request.idsIpsAlerts();
        this.logSource = request.logSource();
        this.csvFingerprint = null;
    }
}
