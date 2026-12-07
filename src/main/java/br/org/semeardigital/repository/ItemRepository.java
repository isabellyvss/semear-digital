package br.org.semeardigital.repository;

import br.org.semeardigital.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByItemCestaPadraoTrue();

    List<Item> findAllByOrderByNomeAsc();
}
