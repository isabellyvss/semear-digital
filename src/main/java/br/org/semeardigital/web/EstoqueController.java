package br.org.semeardigital.web;

import br.org.semeardigital.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/itens")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public List<Dtos.ItemSaldo> listar() {
        return estoqueService.listar().stream().map(Dtos.ItemSaldo::de).toList();
    }

    @PostMapping("/{id}/entradas")
    public Dtos.ItemSaldo registrarEntrada(@PathVariable Long id, @Valid @RequestBody Dtos.NovaEntrada entrada,
                                           Principal usuario) {
        return Dtos.ItemSaldo.de(estoqueService.registrarEntrada(id, entrada.quantidade(), entrada.origem(),
                usuario.getName()));
    }
}
