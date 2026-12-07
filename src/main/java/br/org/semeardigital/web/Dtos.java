package br.org.semeardigital.web;

import br.org.semeardigital.domain.Familia;
import br.org.semeardigital.domain.Item;
import br.org.semeardigital.domain.Prioridade;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Objetos de entrada e saída da API. Validação oficial acontece aqui, no servidor (RNF02). */
public final class Dtos {

    private Dtos() {
    }

    /** Rejeita marcação HTML/script nos campos de texto (proteção contra XSS armazenado). */
    static final String SEM_HTML = "^[^<>]*$";

    public record NovaFamilia(
            @NotBlank @Size(max = 120) @Pattern(regexp = SEM_HTML, message = "não pode conter < ou >") String nomeResponsavel,
            @NotBlank @Pattern(regexp = "^[0-9()\\-\\s+]{10,20}$", message = "telefone inválido") String telefone,
            @NotBlank @Size(max = 200) @Pattern(regexp = SEM_HTML, message = "não pode conter < ou >") String endereco,
            @Min(1) @Max(30) int qtdMoradores,
            Prioridade prioridade,
            @AssertTrue(message = "é obrigatório registrar o consentimento") boolean consentimentoLgpd) {
    }

    /**
     * Resumo exibido na busca. Mostra só o bairro (não o endereço completo), para diferenciar
     * famílias com nomes parecidos sem expor dados desnecessários (ajuste da 1ª validação).
     */
    public record FamiliaResumo(Long id, String nomeResponsavel, String telefone, String bairro,
                                boolean disponivel, LocalDateTime ultimaRetiradaNoMes) {
        public static FamiliaResumo de(Familia f, LocalDateTime ultimaRetirada) {
            return new FamiliaResumo(f.getId(), f.getNomeResponsavel(), f.getTelefoneMascarado(),
                    bairroDe(f.getEndereco()), ultimaRetirada == null, ultimaRetirada);
        }

        static String bairroDe(String endereco) {
            if (endereco == null) {
                return "";
            }
            int i = endereco.lastIndexOf(" - ");
            return i >= 0 ? endereco.substring(i + 3).trim() : "";
        }
    }

    public record NovaEntrega(@NotNull Long familiaId) {
    }

    public record ItemBaixado(String nome, BigDecimal quantidade, String unidade) {
    }

    public record AlertaEstoque(String nome, BigDecimal saldoAtual, BigDecimal quantidadeMinima, String unidade) {
        public static AlertaEstoque de(Item i) {
            return new AlertaEstoque(i.getNome(), i.getSaldoAtual(), i.getQuantidadeMinima(), i.getUnidade());
        }
    }

    public record EntregaRegistrada(Long id, String familia, LocalDateTime dataHora, String registradoPor,
                                    List<ItemBaixado> itensBaixados, List<AlertaEstoque> alertas) {
    }

    public record NovaEntrada(@NotNull @Positive BigDecimal quantidade,
                              @Size(max = 120) @Pattern(regexp = SEM_HTML, message = "não pode conter < ou >") String origem) {
    }

    public record ItemSaldo(Long id, String nome, String unidade, BigDecimal saldoAtual, BigDecimal quantidadeMinima,
                            boolean emFalta) {
        public static ItemSaldo de(Item i) {
            return new ItemSaldo(i.getId(), i.getNome(), i.getUnidade(), i.getSaldoAtual(),
                    i.getQuantidadeMinima(), i.abaixoDoMinimo());
        }
    }

    public record Erro(String mensagem, String detalhe) {
    }
}
