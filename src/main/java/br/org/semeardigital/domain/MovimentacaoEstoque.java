package br.org.semeardigital.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacao_estoque")
public class MovimentacaoEstoque {

    public enum Tipo { ENTRADA, SAIDA, AJUSTE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidade;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(length = 120)
    private String origem;

    @ManyToOne
    @JoinColumn(name = "entrega_id")
    private Entrega entrega;

    @Column(name = "registrado_por", nullable = false, length = 80)
    private String registradoPor;

    protected MovimentacaoEstoque() {
    }

    public MovimentacaoEstoque(Item item, Tipo tipo, BigDecimal quantidade, String origem,
                               Entrega entrega, String registradoPor, LocalDateTime dataHora) {
        this.item = item;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.origem = origem;
        this.entrega = entrega;
        this.registradoPor = registradoPor;
        this.dataHora = dataHora;
    }

    public Long getId() { return id; }
    public Item getItem() { return item; }
    public Tipo getTipo() { return tipo; }
    public BigDecimal getQuantidade() { return quantidade; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getOrigem() { return origem; }
    public Entrega getEntrega() { return entrega; }
    public String getRegistradoPor() { return registradoPor; }
}
