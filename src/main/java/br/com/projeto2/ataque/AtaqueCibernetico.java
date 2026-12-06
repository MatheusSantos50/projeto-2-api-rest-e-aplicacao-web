package br.com.projeto2.ataque;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Mapeamento somente de leitura dos campos usados pela API nesta etapa. */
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

    @Column(name = "attack_type", length = 32)
    private String attackType;

    protected AtaqueCibernetico() {
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getSourceIpAddress() {
        return sourceIpAddress;
    }

    public String getDestinationIpAddress() {
        return destinationIpAddress;
    }

    public String getAttackType() {
        return attackType;
    }
}
