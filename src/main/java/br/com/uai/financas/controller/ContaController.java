package br.com.uai.financas.controller;

import br.com.uai.financas.dto.ContaRequest;
import br.com.uai.financas.dto.ContaResponse;
import br.com.uai.financas.model.Conta;
import br.com.uai.financas.service.ContaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/contas")
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @GetMapping
    public ResponseEntity<List<ContaResponse>> listar() {
        List<ContaResponse> contas = contaService.listar()
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(contas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContaResponse> buscarPorId(@PathVariable Long id) {
        Conta conta = contaService.buscarPorId(id);
        return ResponseEntity.ok(toResponse(conta));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<ContaResponse>> listarPorUsuario(@PathVariable Long usuarioId) {
        List<ContaResponse> contas = contaService.listarPorUsuario(usuarioId)
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(contas);
    }

    @PostMapping
    public ResponseEntity<ContaResponse> salvar(@Valid @RequestBody ContaRequest request) {
        Conta conta = contaService.salvar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(conta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContaResponse> atualizar(@PathVariable Long id,
                                                   @Valid @RequestBody ContaRequest request) {
        Conta conta = contaService.atualizar(id, request);
        return ResponseEntity.ok(toResponse(conta));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        contaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    private ContaResponse toResponse(Conta conta) {
        return new ContaResponse(
                conta.getId(),
                conta.getNome(),
                conta.getTipo(),
                conta.getSaldo(),
                conta.getUsuario().getId()
        );
    }
}
