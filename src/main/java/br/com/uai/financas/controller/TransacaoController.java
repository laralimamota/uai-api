package br.com.uai.financas.controller;

import br.com.uai.financas.dto.PagamentoTransacaoRequest;
import br.com.uai.financas.dto.TransacaoRequest;
import br.com.uai.financas.dto.TransacaoResponse;
import br.com.uai.financas.model.Transacao;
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

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @GetMapping
    public ResponseEntity<List<TransacaoResponse>> listar(@RequestParam(required = false) Long usuario,
                                                          @RequestParam(required = false) String competencia,
                                                          @RequestParam(required = false) Long recorrenciaId,
                                                          @RequestParam(required = false) Long parcelamentoId) {
        List<Transacao> transacoes;

        if (recorrenciaId != null) {
            transacoes = transacaoService.listarPorRecorrencia(recorrenciaId);
        } else if (parcelamentoId != null) {
            transacoes = transacaoService.listarPorParcelamento(parcelamentoId);
        } else if (usuario != null && competencia != null) {
            YearMonth yearMonth = YearMonth.parse(competencia);
            transacoes = transacaoService.listarPorUsuarioECompetencia(usuario, yearMonth);
        } else {
            transacoes = transacaoService.listarTodos();
        }

        List<TransacaoResponse> responses = transacoes.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransacaoResponse> buscarPorId(@PathVariable Long id) {
        Transacao transacao = transacaoService.buscarPorId(id);
        return ResponseEntity.ok(toResponse(transacao));
    }

    @PostMapping
    public ResponseEntity<TransacaoResponse> salvar(@Valid @RequestBody TransacaoRequest request) {
        Transacao transacao = transacaoService.salvar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(transacao));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransacaoResponse> atualizar(@PathVariable Long id,
                                                       @Valid @RequestBody TransacaoRequest request) {
        Transacao transacao = transacaoService.atualizar(id, request);
        return ResponseEntity.ok(toResponse(transacao));
    }

    @PutMapping("/{id}/pagar")
    public ResponseEntity<TransacaoResponse> pagar(@PathVariable Long id,
                                                   @Valid @RequestBody PagamentoTransacaoRequest request) {
        Transacao transacao = transacaoService.registrarPagamento(id, request);
        return ResponseEntity.ok(toResponse(transacao));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        transacaoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    private TransacaoResponse toResponse(Transacao transacao) {
        Long contaId = transacao.getConta() != null ? transacao.getConta().getId() : null;
        Long recorrenciaId = transacao.getRecorrencia() != null ? transacao.getRecorrencia().getId() : null;
        Long parcelamentoId = transacao.getParcelamento() != null ? transacao.getParcelamento().getId() : null;

        return new TransacaoResponse(
                transacao.getId(),
                transacao.getUsuario().getId(),
                contaId,
                recorrenciaId,
                parcelamentoId,
                transacao.getDescricao(),
                transacao.getValor(),
                transacao.getTipo(),
                transacao.getStatus(),
                transacao.getCompetencia(),
                transacao.getDataPagamento()
        );
    }
}
