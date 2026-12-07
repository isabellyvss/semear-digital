package br.org.semeardigital.service;

import br.org.semeardigital.domain.Item;
import br.org.semeardigital.domain.MovimentacaoEstoque;
import br.org.semeardigital.domain.RegraNegocioException;
import br.org.semeardigital.repository.ItemRepository;
import br.org.semeardigital.repository.MovimentacaoEstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EstoqueService {

    private final ItemRepository itens;
    private final MovimentacaoEstoqueRepository movimentacoes;
    private final Clock clock;

    public EstoqueService(ItemRepository itens, MovimentacaoEstoqueRepository movimentacoes, Clock clock) {
        this.itens = itens;
        this.movimentacoes = movimentacoes;
        this.clock = clock;
    }

    /** RF04: registra a entrada de uma doação e gera a movimentação correspondente. */
    @Transactional
    public Item registrarEntrada(Long itemId, BigDecimal quantidade, String origem, String usuario) {
        Item item = itens.findById(itemId)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado."));
        item.entrada(quantidade);
        movimentacoes.save(new MovimentacaoEstoque(item, MovimentacaoEstoque.Tipo.ENTRADA, quantidade,
                origem, null, usuario, LocalDateTime.now(clock)));
        return item;
    }

    /** RF04: lista os itens com os que estão abaixo do mínimo primeiro. */
    @Transactional(readOnly = true)
    public List<Item> listar() {
        return itens.findAllByOrderByNomeAsc().stream()
                .sorted((a, b) -> Boolean.compare(b.abaixoDoMinimo(), a.abaixoDoMinimo()))
                .toList();
    }
}
