package br.com.uai.financas.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class PagamentoTransacaoRequest {

    @NotNull
    private Long contaId;

    private LocalDate dataPagamento;

    public Long getContaId() {
        return contaId;
    }

    public void setContaId(Long contaId) {
        this.contaId = contaId;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }
}
