package br.com.uai.financas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ParcelamentoResponse {

    private Long id;
    private Long usuarioId;
    private Long contaPadraoId;
    private String nome;
    private String categoria;
    private BigDecimal valorTotal;
    private BigDecimal valorParcela;
    private Integer qtdParcelas;
    private Integer qtdPagas;
    private LocalDate inicio;
    private boolean ativo;

    public ParcelamentoResponse(Long id,
                                Long usuarioId,
                                Long contaPadraoId,
                                String nome,
                                String categoria,
                                BigDecimal valorTotal,
                                BigDecimal valorParcela,
                                Integer qtdParcelas,
                                Integer qtdPagas,
                                LocalDate inicio,
                                boolean ativo) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.contaPadraoId = contaPadraoId;
        this.nome = nome;
        this.categoria = categoria;
        this.valorTotal = valorTotal;
        this.valorParcela = valorParcela;
        this.qtdParcelas = qtdParcelas;
        this.qtdPagas = qtdPagas;
        this.inicio = inicio;
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Long getContaPadraoId() {
        return contaPadraoId;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public BigDecimal getValorParcela() {
        return valorParcela;
    }

    public Integer getQtdParcelas() {
        return qtdParcelas;
    }

    public Integer getQtdPagas() {
        return qtdPagas;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
