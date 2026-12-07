package br.org.semeardigital.service;

import br.org.semeardigital.domain.Familia;
import br.org.semeardigital.domain.Prioridade;
import br.org.semeardigital.domain.RegraNegocioException;
import br.org.semeardigital.repository.FamiliaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FamiliaService {

    private final FamiliaRepository familias;

    public FamiliaService(FamiliaRepository familias) {
        this.familias = familias;
    }

    /** RF01: cadastro com telefone único entre famílias ativas e consentimento LGPD obrigatório. */
    @Transactional
    public Familia cadastrar(String nome, String telefone, String endereco, int qtdMoradores,
                             Prioridade prioridade, boolean consentimentoLgpd) {
        if (!consentimentoLgpd) {
            throw new RegraNegocioException("O cadastro só pode ser salvo com o consentimento da família.");
        }
        String telefoneLimpo = telefone.replaceAll("\\D", "");
        if (familias.existsByTelefoneAndAtivaTrue(telefoneLimpo)) {
            throw new RegraNegocioException("Telefone já cadastrado.");
        }
        Familia familia = new Familia(nome.trim(), telefoneLimpo, endereco.trim(), qtdMoradores,
                prioridade == null ? Prioridade.MEDIA : prioridade, true);
        return familias.save(familia);
    }

    /** RF02: busca a partir de 3 caracteres. */
    @Transactional(readOnly = true)
    public List<Familia> buscar(String termo) {
        if (termo == null || termo.trim().length() < 3) {
            throw new RegraNegocioException("Digite pelo menos 3 caracteres para buscar.");
        }
        return familias.buscar(termo.trim());
    }
}
