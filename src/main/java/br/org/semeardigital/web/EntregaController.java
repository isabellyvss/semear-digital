package br.org.semeardigital.web;

import br.org.semeardigital.service.EntregaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/entregas")
public class EntregaController {

    private final EntregaService entregaService;

    public EntregaController(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dtos.EntregaRegistrada registrar(@Valid @RequestBody Dtos.NovaEntrega nova, Principal usuario) {
        EntregaService.ResultadoEntrega r = entregaService.registrar(nova.familiaId(), usuario.getName());
        return new Dtos.EntregaRegistrada(
                r.entrega().getId(),
                r.entrega().getFamilia().getNomeResponsavel(),
                r.entrega().getDataHora(),
                r.entrega().getRegistradoPor(),
                r.itensBaixados().stream()
                        .map(i -> new Dtos.ItemBaixado(i.getNome(), i.getQtdPorCesta(), i.getUnidade()))
                        .toList(),
                r.itensAbaixoDoMinimo().stream().map(Dtos.AlertaEstoque::de).toList());
    }
}
