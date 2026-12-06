package br.com.projeto2.ataque;

import br.com.projeto2.relatorio.AtaqueRelatorioLinha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AtaqueCiberneticoRepository extends
        JpaRepository<AtaqueCibernetico, Long>, JpaSpecificationExecutor<AtaqueCibernetico> {

    Page<AtaqueCibernetico> findAllByDeletedFalse(Pageable pageable);

    Optional<AtaqueCibernetico> findByIdAndDeletedFalse(Long id);

    Optional<AtaqueCibernetico> findFirstByDeletedFalseOrderByIdAsc();

    @Query("""
            SELECT new br.com.projeto2.relatorio.AtaqueRelatorioLinha(
                a.id, a.timestamp, a.sourceIpAddress, a.destinationIpAddress, a.protocol,
                a.attackType, a.severityLevel, a.actionTaken, a.networkSegment, a.anomalyScores)
            FROM AtaqueCibernetico a
            WHERE a.deleted = false
            """)
    Slice<AtaqueRelatorioLinha> buscarLinhasRelatorio(Pageable pageable);

    @Query(value = """
            SELECT COALESCE(attack_type, 'Sem tipo informado') AS "attackType", COUNT(*) AS total
            FROM ataque_cibernetico
            WHERE deleted = FALSE
            GROUP BY attack_type
            ORDER BY COUNT(*) DESC, "attackType" ASC
            """, nativeQuery = true)
    List<AtaquePorTipoProjection> estatisticasPorTipo();
}
