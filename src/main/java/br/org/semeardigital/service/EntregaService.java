package br.org.semeardigital.service;

import br.org.semeardigital.domain.Entrega;
import br.org.semeardigital.domain.EntregaDuplicadaException;
import br.org.semeardigital.domain.Familia;
import br.org.semeardigital.domain.Item;
import br.org.semeardigital.domain.MovimentacaoEstoque;
import br.org.semeardigital.domain.RegraNegocioException;
import br.org.semeardigital.repository.EntregaRepository;
import br.org.semeardigital.repository.FamiliaRepository;
import br.org.semeardigital.repository.ItemRepository;
import br.org.semeardigital.repository.MovimentacaoEstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class EntregaService {

    private final FamiliaRepository familias;
    private final EntregaRepository entregas;
    private final ItemRepository itens;
    private final MovimentacaoEstoqueRepository movimentacoes;
    private final Clock clock;

    public EntregaService(FamiliaRepository familias, EntregaRepository entregas, ItemRepository itens,
                          MovimentacaoEstoqueRepository movimentacoes, Clock clock) {
        this.familias = familias;
        this.entregas = entregas;
        this.itens = itens;
        this.movimentacoes = movimentacoes;
        this.clock = clock;
    }

    /**
     * RF03: registra a entrega da cesta padrão, dá baixa no estoque e impede uma segunda entrega
     * para a mesma família no mesmo mês. Entrega e saídas são gravadas na mesma transação.
     */
    @Transactional
    public ResultadoEntrega registrar(Long familiaId, String usuario) {
        Familia familia = familias.findById(familiaId)
                .filter(Familia::isAtiva)
                .orElseThrow(() -> new RegraNegocioException("Família não encontrada ou inativa."));

        LocalDateTime agora = LocalDateTime.now(clock);
        String mes = YearMonth.from(agora).toString();

        Optional<Entrega> anterior = entregas.findByFamiliaIdAndMesReferencia(familiaId, mes);
        if (anterior.isPresent()) {
            throw new EntregaDuplicadaException(familia.getNomeResponsavel(), anterior.get().getDataHora());
        }

        List<Item> cesta = itens.findByItemCestaPadraoTrue();
        if (cesta.isEmpty()) {
            throw new RegraNegocioException("Nenhum item está configurado na cesta padrão.");
        }
        List<String> semSaldo = cesta.stream()
                .filter(item -> !item.temSaldoPara(item.getQtdPorCesta()))
                .map(Item::getNome)
                .toList();
        if (!semSaldo.isEmpty()) {
            throw new RegraNegocioException("Estoque insuficiente para montar a cesta: " + String.join(", ", semSaldo) + ".");
        }

        Entrega entrega = entregas.save(new Entrega(familia, usuario, agora));
        for (Item item : cesta) {
            item.saida(item.getQtdPorCesta());
            movimentacoes.save(new MovimentacaoEstoque(item, MovimentacaoEstoque.Tipo.SAIDA,
                    item.getQtdPorCesta(), "Cesta entregue", entrega, usuario, agora));
        }

        List<Item> alertas = cesta.stream().filter(Item::abaixoDoMinimo).toList();
        return new ResultadoEntrega(entrega, cesta, alertas);
    }

    /** Indica se a família já retirou a cesta no mês corrente (usado na busca do RF02). */
    @Transactional(readOnly = true)
    public Optional<Entrega> entregaDoMes(Long familiaId) {
        String mes = YearMonth.now(clock).toString();
        return entregas.findByFamiliaIdAndMesReferencia(familiaId, mes);
    }

    public record ResultadoEntrega(Entrega entrega, List<Item> itensBaixados, List<Item> itensAbaixoDoMinimo) {
    }
}
