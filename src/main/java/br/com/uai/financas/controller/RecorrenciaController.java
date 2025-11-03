package br.com.uai.financas.controller;

import br.com.uai.financas.dto.CompetenciaRequest;
import br.com.uai.financas.dto.RecorrenciaRequest;
import br.com.uai.financas.dto.RecorrenciaResponse;
import br.com.uai.financas.model.Recorrencia;
import br.com.uai.financas.service.RecorrenciaService;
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
@RequestMapping("/api/recorrencias")
public class RecorrenciaController {

    private final RecorrenciaService recorrenciaService;

    public RecorrenciaController(RecorrenciaService recorrenciaService) {
        this.recorrenciaService = recorrenciaService;
    }

    @GetMapping
    public ResponseEntity<List<RecorrenciaResponse>> listar(@RequestParam(required = false) Long usuarioId) {
        List<Recorrencia> recorrencias = usuarioId != null
                ? recorrenciaService.listarPorUsuario(usuarioId)
                : recorrenciaService.listarTodos();

        List<RecorrenciaResponse> responses = recorrencias.stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<RecorrenciaResponse> criar(@Valid @RequestBody RecorrenciaRequest request) {
        Recorrencia recorrencia = recorrenciaService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(recorrencia));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecorrenciaResponse> atualizar(@PathVariable Long id,
                                                         @Valid @RequestBody RecorrenciaRequest request) {
        Recorrencia recorrencia = recorrenciaService.atualizar(id, request);
        return ResponseEntity.ok(toResponse(recorrencia));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> encerrar(@PathVariable Long id) {
        recorrenciaService.encerrar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/gerar")
    public ResponseEntity<Void> gerarTransacao(@PathVariable Long id,
                                               @Valid @RequestBody CompetenciaRequest request) {
        YearMonth competencia = YearMonth.of(request.getAno(), request.getMes());
        recorrenciaService.gerarTransacaoIndividual(id, competencia);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/gerar")
    public ResponseEntity<Void> gerarTransacoesDoMes(@RequestParam Long usuarioId,
                                                     @Valid @RequestBody CompetenciaRequest request) {
        YearMonth competencia = YearMonth.of(request.getAno(), request.getMes());
        recorrenciaService.gerarTransacoesDoMes(usuarioId, competencia);
        return ResponseEntity.noContent().build();
    }

    private RecorrenciaResponse toResponse(Recorrencia recorrencia) {
        Long contaPadraoId = recorrencia.getContaPadrao() != null ? recorrencia.getContaPadrao().getId() : null;
        return new RecorrenciaResponse(
                recorrencia.getId(),
                recorrencia.getUsuario().getId(),
                contaPadraoId,
                recorrencia.getNome(),
                recorrencia.getCategoria(),
                recorrencia.getValorMensal(),
                recorrencia.getDescricao(),
                recorrencia.isAtivo(),
                recorrencia.getInicio(),
                recorrencia.getFim()
        );
    }
}
