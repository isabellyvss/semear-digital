package br.org.semeardigital.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Entity
@Table(name = "entrega",
        uniqueConstraints = @UniqueConstraint(name = "uk_entrega_familia_mes",
                columnNames = {"familia_id", "mes_referencia"}))
public class Entrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "familia_id", nullable = false)
    private Familia familia;

    @Column(name = "registrado_por", nullable = false, length = 80)
    private String registradoPor;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    /** Formato AAAA-MM. Junto com familia_id, forma a restrição única que impede cesta duplicada. */
    @Column(name = "mes_referencia", nullable = false, length = 7)
    private String mesReferencia;

    protected Entrega() {
    }

    public Entrega(Familia familia, String registradoPor, LocalDateTime dataHora) {
        this.familia = familia;
        this.registradoPor = registradoPor;
        this.dataHora = dataHora;
        this.mesReferencia = YearMonth.from(dataHora).toString();
    }

    public Long getId() { return id; }
    public Familia getFamilia() { return familia; }
    public String getRegistradoPor() { return registradoPor; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getMesReferencia() { return mesReferencia; }
}
