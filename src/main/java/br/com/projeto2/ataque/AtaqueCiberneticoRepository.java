package br.com.projeto2.ataque;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AtaqueCiberneticoRepository extends JpaRepository<AtaqueCibernetico, Long> {

    Optional<AtaqueCibernetico> findFirstByOrderByIdAsc();
}
