package br.org.semeardigital.repository;

import br.org.semeardigital.domain.Familia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FamiliaRepository extends JpaRepository<Familia, Long> {

    boolean existsByTelefoneAndAtivaTrue(String telefone);

    /** Busca por parte do nome ou do telefone, apenas famílias ativas. Consulta parametrizada (sem concatenação de SQL). */
    @Query("""
            select f from Familia f
            where f.ativa = true
              and (lower(f.nomeResponsavel) like lower(concat('%', :termo, '%'))
                   or f.telefone like concat('%', :termo, '%'))
            order by f.nomeResponsavel
            """)
    List<Familia> buscar(@Param("termo") String termo);
}
