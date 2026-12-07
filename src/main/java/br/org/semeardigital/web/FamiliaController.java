package br.org.semeardigital.web;

import br.org.semeardigital.domain.Entrega;
import br.org.semeardigital.domain.Familia;
import br.org.semeardigital.service.EntregaService;
import br.org.semeardigital.service.FamiliaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/familias")
public class FamiliaController {

    private final FamiliaService familiaService;
    private final EntregaService entregaService;

    public FamiliaController(FamiliaService familiaService, EntregaService entregaService) {
        this.familiaService = familiaService;
        this.entregaService = entregaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dtos.FamiliaResumo cadastrar(@Valid @RequestBody Dtos.NovaFamilia nova) {
        Familia f = familiaService.cadastrar(nova.nomeResponsavel(), nova.telefone(), nova.endereco(),
                nova.qtdMoradores(), nova.prioridade(), nova.consentimentoLgpd());
        return Dtos.FamiliaResumo.de(f, null);
    }

    @GetMapping
    public List<Dtos.FamiliaResumo> buscar(@RequestParam("busca") String termo) {
        return familiaService.buscar(termo).stream()
                .map(f -> Dtos.FamiliaResumo.de(f,
                        entregaService.entregaDoMes(f.getId()).map(Entrega::getDataHora).orElse(null)))
                .toList();
    }
}
