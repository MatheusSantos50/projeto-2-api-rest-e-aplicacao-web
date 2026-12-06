package br.com.projeto2.ataque;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface AtaqueCiberneticoRepository extends
        JpaRepository<AtaqueCibernetico, Long>, JpaSpecificationExecutor<AtaqueCibernetico> {

    List<AtaqueCibernetico> findAllByDeletedFalseOrderByIdAsc();

    Optional<AtaqueCibernetico> findByIdAndDeletedFalse(Long id);

    Optional<AtaqueCibernetico> findFirstByDeletedFalseOrderByIdAsc();
}
