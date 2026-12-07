package br.org.semeardigital.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    @Column(nullable = false, length = 20)
    private String unidade;

    @Column(name = "saldo_atual", nullable = false, precision = 10, scale = 2)
    private BigDecimal saldoAtual = BigDecimal.ZERO;

    @Column(name = "quantidade_minima", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidadeMinima = BigDecimal.ZERO;

    @Column(name = "qtd_por_cesta", nullable = false, precision = 10, scale = 2)
    private BigDecimal qtdPorCesta = BigDecimal.ZERO;

    @Column(name = "item_cesta_padrao", nullable = false)
    private boolean itemCestaPadrao;

    protected Item() {
    }

    public Item(String nome, String unidade, BigDecimal quantidadeMinima, BigDecimal qtdPorCesta,
                boolean itemCestaPadrao) {
        this.nome = nome;
        this.unidade = unidade;
        this.quantidadeMinima = quantidadeMinima;
        this.qtdPorCesta = qtdPorCesta;
        this.itemCestaPadrao = itemCestaPadrao;
    }

    public void entrada(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }
        this.saldoAtual = this.saldoAtual.add(quantidade);
    }

    public void saida(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }
        if (saldoAtual.compareTo(quantidade) < 0) {
            throw new RegraNegocioException("Saldo insuficiente de " + nome + ".");
        }
        this.saldoAtual = this.saldoAtual.subtract(quantidade);
    }

    public boolean temSaldoPara(BigDecimal quantidade) {
        return saldoAtual.compareTo(quantidade) >= 0;
    }

    public boolean abaixoDoMinimo() {
        return saldoAtual.compareTo(quantidadeMinima) < 0;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getUnidade() { return unidade; }
    public BigDecimal getSaldoAtual() { return saldoAtual; }
    public BigDecimal getQuantidadeMinima() { return quantidadeMinima; }
    public BigDecimal getQtdPorCesta() { return qtdPorCesta; }
    public boolean isItemCestaPadrao() { return itemCestaPadrao; }
}
