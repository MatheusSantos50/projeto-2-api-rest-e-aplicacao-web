package br.com.projeto2.ataque;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AtaqueCiberneticoRepository extends JpaRepository<AtaqueCibernetico, Long> {

    List<AtaqueCibernetico> findAllByDeletedFalseOrderByIdAsc();

    Optional<AtaqueCibernetico> findByIdAndDeletedFalse(Long id);

    Optional<AtaqueCibernetico> findFirstByDeletedFalseOrderByIdAsc();
}
