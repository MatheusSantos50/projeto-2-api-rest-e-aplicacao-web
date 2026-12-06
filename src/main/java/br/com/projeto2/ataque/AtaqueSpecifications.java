package br.com.projeto2.ataque;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Locale;

public final class AtaqueSpecifications {

    private AtaqueSpecifications() {
    }

    public static Specification<AtaqueCibernetico> comFiltro(AtaqueFiltro filtro) {
        Specification<AtaqueCibernetico> specification =
                (root, query, builder) -> builder.isFalse(root.get("deleted"));

        specification = specification.and(igualIgnorandoMaiusculas("attackType", filtro.attackType()));
        specification = specification.and(igualIgnorandoMaiusculas("protocol", filtro.protocol()));
        specification = specification.and(igualIgnorandoMaiusculas("severityLevel", filtro.severityLevel()));
        specification = specification.and(igualIgnorandoMaiusculas("actionTaken", filtro.actionTaken()));
        specification = specification.and(igualIgnorandoMaiusculas("sourceIpAddress", filtro.sourceIpAddress()));
        specification = specification.and(igualIgnorandoMaiusculas("destinationIpAddress", filtro.destinationIpAddress()));
        specification = specification.and(igualIgnorandoMaiusculas("networkSegment", filtro.networkSegment()));

        if (filtro.fromTimestamp() != null) {
            specification = specification.and((root, query, builder) ->
                    builder.greaterThanOrEqualTo(root.<java.time.LocalDateTime>get("timestamp"), filtro.fromTimestamp()));
        }
        if (filtro.toTimestamp() != null) {
            specification = specification.and((root, query, builder) ->
                    builder.lessThanOrEqualTo(root.<java.time.LocalDateTime>get("timestamp"), filtro.toTimestamp()));
        }
        if (filtro.minimumAnomalyScore() != null) {
            specification = specification.and((root, query, builder) ->
                    builder.greaterThanOrEqualTo(root.<BigDecimal>get("anomalyScores"), filtro.minimumAnomalyScore()));
        }
        if (filtro.maximumAnomalyScore() != null) {
            specification = specification.and((root, query, builder) ->
                    builder.lessThanOrEqualTo(root.<BigDecimal>get("anomalyScores"), filtro.maximumAnomalyScore()));
        }
        return specification;
    }

    private static Specification<AtaqueCibernetico> igualIgnorandoMaiusculas(String campo, String valor) {
        if (valor == null || valor.isBlank()) {
            return (root, query, builder) -> builder.conjunction();
        }
        String valorNormalizado = valor.trim().toLowerCase(Locale.ROOT);
        return (root, query, builder) ->
                builder.equal(builder.lower(root.get(campo)), valorNormalizado);
    }
}
