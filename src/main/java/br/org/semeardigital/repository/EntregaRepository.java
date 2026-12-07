package br.org.semeardigital.repository;

import br.org.semeardigital.domain.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {

    Optional<Entrega> findByFamiliaIdAndMesReferencia(Long familiaId, String mesReferencia);

    List<Entrega> findByMesReferencia(String mesReferencia);

    long countByMesReferencia(String mesReferencia);
}
