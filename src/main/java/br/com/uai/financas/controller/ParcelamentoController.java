package br.com.uai.financas.controller;

import br.com.uai.financas.dto.ParcelamentoRequest;
import br.com.uai.financas.dto.ParcelamentoResponse;
import br.com.uai.financas.dto.RegistroPagamentoRequest;
import br.com.uai.financas.dto.TransacaoResponse;
import br.com.uai.financas.model.Parcelamento;
import br.com.uai.financas.model.Transacao;
import br.com.uai.financas.service.ParcelamentoService;
import br.com.uai.financas.service.TransacaoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/parcelamentos")
public class ParcelamentoController {

    private final ParcelamentoService parcelamentoService;
    private final TransacaoService transacaoService;

    public ParcelamentoController(ParcelamentoService parcelamentoService,
                                  TransacaoService transacaoService) {
        this.parcelamentoService = parcelamentoService;
        this.transacaoService = transacaoService;
    }

    @GetMapping
    public ResponseEntity<List<ParcelamentoResponse>> listar(@RequestParam(required = false) Long usuarioId) {
        List<Parcelamento> parcelamentos = usuarioId != null
                ? parcelamentoService.listarPorUsuario(usuarioId)
                : parcelamentoService.listarTodos();

        List<ParcelamentoResponse> responses = parcelamentos.stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<ParcelamentoResponse> criar(@Valid @RequestBody ParcelamentoRequest request) {
        Parcelamento parcelamento = parcelamentoService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(parcelamento));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ParcelamentoResponse> atualizar(@PathVariable Long id,
                                                          @Valid @RequestBody ParcelamentoRequest request) {
        Parcelamento parcelamento = parcelamentoService.atualizar(id, request);
        return ResponseEntity.ok(toResponse(parcelamento));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> encerrar(@PathVariable Long id) {
        parcelamentoService.encerrar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/registrar-pagamento")
    public ResponseEntity<TransacaoResponse> registrarPagamento(@PathVariable Long id,
                                                                @Valid @RequestBody RegistroPagamentoRequest request) {
        Transacao transacao = parcelamentoService.registrarPagamento(id, request);
        TransacaoResponse response = new TransacaoResponse(
                transacao.getId(),
                transacao.getUsuario().getId(),
                transacao.getConta() != null ? transacao.getConta().getId() : null,
                transacao.getRecorrencia() != null ? transacao.getRecorrencia().getId() : null,
                transacao.getParcelamento() != null ? transacao.getParcelamento().getId() : null,
                transacao.getDescricao(),
                transacao.getValor(),
                transacao.getTipo(),
                transacao.getStatus(),
                transacao.getCompetencia(),
                transacao.getDataPagamento()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/transacoes")
    public ResponseEntity<List<TransacaoResponse>> listarTransacoes(@PathVariable Long id) {
        List<TransacaoResponse> responses = transacaoService.listarPorParcelamento(id).stream()
                .map(transacao -> new TransacaoResponse(
                        transacao.getId(),
                        transacao.getUsuario().getId(),
                        transacao.getConta() != null ? transacao.getConta().getId() : null,
                        transacao.getRecorrencia() != null ? transacao.getRecorrencia().getId() : null,
                        transacao.getParcelamento() != null ? transacao.getParcelamento().getId() : null,
                        transacao.getDescricao(),
                        transacao.getValor(),
                        transacao.getTipo(),
                        transacao.getStatus(),
                        transacao.getCompetencia(),
                        transacao.getDataPagamento()
                ))
                .toList();
        return ResponseEntity.ok(responses);
    }

    private ParcelamentoResponse toResponse(Parcelamento parcelamento) {
        Long contaPadraoId = parcelamento.getContaPadrao() != null ? parcelamento.getContaPadrao().getId() : null;
        return new ParcelamentoResponse(
                parcelamento.getId(),
                parcelamento.getUsuario().getId(),
                contaPadraoId,
                parcelamento.getNome(),
                parcelamento.getCategoria(),
                parcelamento.getValorTotal(),
                parcelamento.getValorParcela(),
                parcelamento.getQtdParcelas(),
                parcelamento.getQtdPagas(),
                parcelamento.getInicio(),
                parcelamento.isAtivo()
        );
    }
}
