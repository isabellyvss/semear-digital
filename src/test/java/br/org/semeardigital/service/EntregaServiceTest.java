package br.org.semeardigital.service;

import br.org.semeardigital.domain.Entrega;
import br.org.semeardigital.domain.EntregaDuplicadaException;
import br.org.semeardigital.domain.Familia;
import br.org.semeardigital.domain.Item;
import br.org.semeardigital.domain.Prioridade;
import br.org.semeardigital.domain.RegraNegocioException;
import br.org.semeardigital.repository.EntregaRepository;
import br.org.semeardigital.repository.FamiliaRepository;
import br.org.semeardigital.repository.ItemRepository;
import br.org.semeardigital.repository.MovimentacaoEstoqueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Testes unitários das regras de negócio do registro de entrega (RF03). */
@ExtendWith(MockitoExtension.class)
class EntregaServiceTest {

    @Mock FamiliaRepository familias;
    @Mock EntregaRepository entregas;
    @Mock ItemRepository itens;
    @Mock MovimentacaoEstoqueRepository movimentacoes;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-19T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));
    private EntregaService service;
    private Familia maria;

    @BeforeEach
    void setUp() {
        service = new EntregaService(familias, entregas, itens, movimentacoes, clock);
        maria = new Familia("Maria Aparecida Souza", "11987654521", "Rua das Flores, 100", 4, Prioridade.ALTA, true);
        maria.definirIdParaTeste(1L);
    }

    private Item item(String nome, String saldo, String minimo, String porCesta) {
        Item i = new Item(nome, "un", new BigDecimal(minimo), new BigDecimal(porCesta), true);
        i.entrada(new BigDecimal(saldo));
        return i;
    }

    @Test
    void registraEntregaEDaBaixaNoEstoque() {
        Item arroz = item("Arroz", "20", "5", "5");
        when(familias.findById(1L)).thenReturn(Optional.of(maria));
        when(entregas.findByFamiliaIdAndMesReferencia(1L, "2026-12")).thenReturn(Optional.empty());
        when(itens.findByItemCestaPadraoTrue()).thenReturn(List.of(arroz));
        when(entregas.save(any())).thenAnswer(inv -> inv.getArgument(0));

        EntregaService.ResultadoEntrega r = service.registrar(1L, "marcia");

        assertThat(r.entrega().getMesReferencia()).isEqualTo("2026-12");
        assertThat(r.entrega().getRegistradoPor()).isEqualTo("marcia");
        assertThat(arroz.getSaldoAtual()).isEqualByComparingTo("15");
        assertThat(r.itensAbaixoDoMinimo()).isEmpty();
        verify(movimentacoes, times(1)).save(any());
    }

    @Test
    void bloqueiaSegundaEntregaNoMesmoMes() {
        Entrega anterior = new Entrega(maria, "voluntario", LocalDateTime.of(2026, 12, 5, 9, 30));
        when(familias.findById(1L)).thenReturn(Optional.of(maria));
        when(entregas.findByFamiliaIdAndMesReferencia(1L, "2026-12")).thenReturn(Optional.of(anterior));

        assertThatThrownBy(() -> service.registrar(1L, "marcia"))
                .isInstanceOf(EntregaDuplicadaException.class)
                .hasMessageContaining("já retirou");
        verify(entregas, never()).save(any());
        verify(movimentacoes, never()).save(any());
    }

    @Test
    void recusaEntregaQuandoFaltaItemDaCesta() {
        Item oleo = item("Óleo", "0.5", "10", "1");
        when(familias.findById(1L)).thenReturn(Optional.of(maria));
        when(entregas.findByFamiliaIdAndMesReferencia(1L, "2026-12")).thenReturn(Optional.empty());
        when(itens.findByItemCestaPadraoTrue()).thenReturn(List.of(oleo));

        assertThatThrownBy(() -> service.registrar(1L, "marcia"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Óleo");
        verify(entregas, never()).save(any());
    }

    @Test
    void geraAlertaQuandoItemFicaAbaixoDoMinimo() {
        Item oleo = item("Óleo", "10", "10", "1");
        when(familias.findById(1L)).thenReturn(Optional.of(maria));
        when(entregas.findByFamiliaIdAndMesReferencia(1L, "2026-12")).thenReturn(Optional.empty());
        when(itens.findByItemCestaPadraoTrue()).thenReturn(List.of(oleo));
        when(entregas.save(any())).thenAnswer(inv -> inv.getArgument(0));

        EntregaService.ResultadoEntrega r = service.registrar(1L, "marcia");

        assertThat(r.itensAbaixoDoMinimo()).extracting(Item::getNome).containsExactly("Óleo");
    }

    @Test
    void recusaFamiliaInativa() {
        maria.inativar();
        when(familias.findById(1L)).thenReturn(Optional.of(maria));

        assertThatThrownBy(() -> service.registrar(1L, "marcia"))
                .isInstanceOf(RegraNegocioException.class);
    }
}
