package br.com.projeto2.ataque;

import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AtaqueService {

    private final AtaqueCiberneticoRepository repository;

    public AtaqueService(AtaqueCiberneticoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<AtaqueResumoResponse> listar(Pageable pageable) {
        return repository.findAllByDeletedFalse(pageable).map(AtaqueResumoResponse::from);
    }

    @Transactional(readOnly = true)
    public AtaqueResumoResponse primeiroRegistro() {
        AtaqueCibernetico ataque = repository.findFirstByDeletedFalseOrderByIdAsc()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nenhum ataque encontrado no banco de dados."));
        return AtaqueResumoResponse.from(ataque);
    }

    @Transactional(readOnly = true)
    public AtaqueResponse buscarPorId(Long id) {
        return AtaqueResponse.from(buscarAtivo(id));
    }

    @Transactional(readOnly = true)
    public Page<AtaqueConsultaResponse> buscar(AtaqueFiltro filtro, Pageable pageable) {
        if (filtro.fromTimestamp() != null && filtro.toTimestamp() != null
                && filtro.fromTimestamp().isAfter(filtro.toTimestamp())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "fromTimestamp deve ser anterior ou igual a toTimestamp.");
        }

        Specification<AtaqueCibernetico> specification = AtaqueSpecifications.comFiltro(filtro);
        return repository.findAll(specification, pageable).map(AtaqueConsultaResponse::from);
    }

    @Transactional(readOnly = true)
    public List<AtaqueEstatisticaResponse> estatisticasPorTipo() {
        return repository.estatisticasPorTipo().stream()
                .map(resultado -> new AtaqueEstatisticaResponse(
                        resultado.getAttackType(), resultado.getTotal()))
                .toList();
    }

    @Transactional
    public AtaqueResponse criar(AtaqueRequest request) {
        AtaqueCibernetico ataque = new AtaqueCibernetico();
        ataque.updateFrom(request);
        return AtaqueResponse.from(repository.save(ataque));
    }

    @Transactional
    public AtaqueResponse atualizar(Long id, AtaqueRequest request) {
        AtaqueCibernetico ataque = buscarAtivo(id);
        ataque.updateFrom(request);
        return AtaqueResponse.from(repository.save(ataque));
    }

    @Transactional
    public void excluirLogicamente(Long id) {
        AtaqueCibernetico ataque = buscarAtivo(id);
        ataque.markDeleted();
        repository.save(ataque);
    }

    private AtaqueCibernetico buscarAtivo(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ataque não encontrado."));
    }
}
