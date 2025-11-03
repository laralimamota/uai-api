package br.com.uai.financas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ParcelamentoRequest {

    @NotNull
    private Long usuarioId;

    private Long contaPadraoId;

    @NotBlank
    private String nome;

    private String categoria;

    @NotNull
    @Positive
    private BigDecimal valorTotal;

    @NotNull
    @Positive
    private Integer qtdParcelas;

    @NotNull
    private LocalDate inicio;

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getContaPadraoId() {
        return contaPadraoId;
    }

    public void setContaPadraoId(Long contaPadraoId) {
        this.contaPadraoId = contaPadraoId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public Integer getQtdParcelas() {
        return qtdParcelas;
    }

    public void setQtdParcelas(Integer qtdParcelas) {
        this.qtdParcelas = qtdParcelas;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public void setInicio(LocalDate inicio) {
        this.inicio = inicio;
    }
}
