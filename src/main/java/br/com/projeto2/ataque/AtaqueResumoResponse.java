package br.com.projeto2.ataque;

import java.time.LocalDateTime;

public record AtaqueResumoResponse(
        Long id,
        LocalDateTime timestamp,
        String sourceIpAddress,
        String destinationIpAddress,
        String attackType) {

    public static AtaqueResumoResponse from(AtaqueCibernetico ataque) {
        return new AtaqueResumoResponse(
                ataque.getId(),
                ataque.getTimestamp(),
                ataque.getSourceIpAddress(),
                ataque.getDestinationIpAddress(),
                ataque.getAttackType());
    }
}
