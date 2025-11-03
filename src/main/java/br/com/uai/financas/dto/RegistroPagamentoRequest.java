package br.com.uai.financas.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class RegistroPagamentoRequest {

    @NotNull
    private Long transacaoId;

    @NotNull
    private Long contaId;

    private LocalDate dataPagamento;

    public Long getTransacaoId() {
        return transacaoId;
    }

    public void setTransacaoId(Long transacaoId) {
        this.transacaoId = transacaoId;
    }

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
