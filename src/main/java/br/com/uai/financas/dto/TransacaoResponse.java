package br.com.uai.financas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransacaoResponse {

    private Long id;
    private Long usuarioId;
    private Long contaId;
    private Long recorrenciaId;
    private Long parcelamentoId;
    private String descricao;
    private BigDecimal valor;
    private String tipo;
    private String status;
    private LocalDate competencia;
    private LocalDate dataPagamento;

    public TransacaoResponse(Long id,
                             Long usuarioId,
                             Long contaId,
                             Long recorrenciaId,
                             Long parcelamentoId,
                             String descricao,
                             BigDecimal valor,
                             String tipo,
                             String status,
                             LocalDate competencia,
                             LocalDate dataPagamento) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.contaId = contaId;
        this.recorrenciaId = recorrenciaId;
        this.parcelamentoId = parcelamentoId;
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
        this.status = status;
        this.competencia = competencia;
        this.dataPagamento = dataPagamento;
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Long getContaId() {
        return contaId;
    }

    public Long getRecorrenciaId() {
        return recorrenciaId;
    }

    public Long getParcelamentoId() {
        return parcelamentoId;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getTipo() {
        return tipo;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getCompetencia() {
        return competencia;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }
}
