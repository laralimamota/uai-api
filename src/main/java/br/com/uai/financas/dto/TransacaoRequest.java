package br.com.uai.financas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransacaoRequest {

    @NotNull
    private Long usuarioId;

    @NotBlank
    private String descricao;

    @NotNull
    @Positive
    private BigDecimal valor;

    @NotBlank
    private String tipo;

    private String status;

    @NotNull
    private LocalDate competencia;

    private LocalDate dataPagamento;

    private Long contaId;

    private Long recorrenciaId;

    private Long parcelamentoId;

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getCompetencia() {
        return competencia;
    }

    public void setCompetencia(LocalDate competencia) {
        this.competencia = competencia;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public Long getContaId() {
        return contaId;
    }

    public void setContaId(Long contaId) {
        this.contaId = contaId;
    }

    public Long getRecorrenciaId() {
        return recorrenciaId;
    }

    public void setRecorrenciaId(Long recorrenciaId) {
        this.recorrenciaId = recorrenciaId;
    }

    public Long getParcelamentoId() {
        return parcelamentoId;
    }

    public void setParcelamentoId(Long parcelamentoId) {
        this.parcelamentoId = parcelamentoId;
    }
}
