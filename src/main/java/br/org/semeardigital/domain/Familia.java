package br.org.semeardigital.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "familia")
public class Familia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_responsavel", nullable = false, length = 120)
    private String nomeResponsavel;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(nullable = false, length = 200)
    private String endereco;

    @Column(name = "qtd_moradores", nullable = false)
    private int qtdMoradores;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Prioridade prioridade = Prioridade.MEDIA;

    @Column(nullable = false)
    private boolean ativa = true;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDate dataCadastro = LocalDate.now();

    @Column(name = "consentimento_lgpd", nullable = false)
    private boolean consentimentoLgpd;

    protected Familia() {
    }

    public Familia(String nomeResponsavel, String telefone, String endereco, int qtdMoradores,
                   Prioridade prioridade, boolean consentimentoLgpd) {
        this.nomeResponsavel = nomeResponsavel;
        this.telefone = telefone;
        this.endereco = endereco;
        this.qtdMoradores = qtdMoradores;
        this.prioridade = prioridade;
        this.consentimentoLgpd = consentimentoLgpd;
    }

    /** Exibe apenas o DDD e os 4 últimos dígitos, para não expor o número completo nas listagens. */
    public String getTelefoneMascarado() {
        String digitos = telefone.replaceAll("\\D", "");
        if (digitos.length() < 6) {
            return "****";
        }
        return "(" + digitos.substring(0, 2) + ") 9****-" + digitos.substring(digitos.length() - 4);
    }

    public Long getId() { return id; }
    public String getNomeResponsavel() { return nomeResponsavel; }
    public String getTelefone() { return telefone; }
    public String getEndereco() { return endereco; }
    public int getQtdMoradores() { return qtdMoradores; }
    public Prioridade getPrioridade() { return prioridade; }
    public boolean isAtiva() { return ativa; }
    public LocalDate getDataCadastro() { return dataCadastro; }
    public boolean isConsentimentoLgpd() { return consentimentoLgpd; }

    public void inativar() { this.ativa = false; }

    /** Usado apenas em testes de unidade, onde não há banco para gerar o id. */
    public void definirIdParaTeste(Long id) { this.id = id; }
}
