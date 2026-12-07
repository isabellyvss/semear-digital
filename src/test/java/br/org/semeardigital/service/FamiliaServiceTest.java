package br.org.semeardigital.service;

import br.org.semeardigital.domain.Familia;
import br.org.semeardigital.domain.Prioridade;
import br.org.semeardigital.domain.RegraNegocioException;
import br.org.semeardigital.repository.FamiliaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Testes unitários do cadastro e da busca de famílias (RF01 e RF02). */
@ExtendWith(MockitoExtension.class)
class FamiliaServiceTest {

    @Mock FamiliaRepository familias;
    @InjectMocks FamiliaService service;

    @Test
    void cadastraFamiliaComTelefoneLimpo() {
        when(familias.existsByTelefoneAndAtivaTrue("11999998888")).thenReturn(false);
        when(familias.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Familia f = service.cadastrar(" Ana Paula ", "(11) 99999-8888", "Rua A, 1", 3, Prioridade.ALTA, true);

        assertThat(f.getTelefone()).isEqualTo("11999998888");
        assertThat(f.getNomeResponsavel()).isEqualTo("Ana Paula");
        assertThat(f.getTelefoneMascarado()).isEqualTo("(11) 9****-8888");
    }

    @Test
    void recusaTelefoneDuplicado() {
        when(familias.existsByTelefoneAndAtivaTrue("11999998888")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar("Ana", "11999998888", "Rua A", 2, null, true))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Telefone já cadastrado.");
    }

    @Test
    void recusaCadastroSemConsentimento() {
        assertThatThrownBy(() -> service.cadastrar("Ana", "11999998888", "Rua A", 2, null, false))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void exigeAoMenosTresCaracteresNaBusca() {
        assertThatThrownBy(() -> service.buscar("ma"))
                .isInstanceOf(RegraNegocioException.class);
    }
}
