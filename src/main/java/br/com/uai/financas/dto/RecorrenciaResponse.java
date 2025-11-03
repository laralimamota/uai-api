package br.com.uai.financas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecorrenciaResponse {

    private Long id;
    private Long usuarioId;
    private Long contaPadraoId;
    private String nome;
    private String categoria;
    private BigDecimal valorMensal;
    private String descricao;
    private boolean ativo;
    private LocalDate inicio;
    private LocalDate fim;

    public RecorrenciaResponse(Long id,
                               Long usuarioId,
                               Long contaPadraoId,
                               String nome,
                               String categoria,
                               BigDecimal valorMensal,
                               String descricao,
                               boolean ativo,
                               LocalDate inicio,
                               LocalDate fim) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.contaPadraoId = contaPadraoId;
        this.nome = nome;
        this.categoria = categoria;
        this.valorMensal = valorMensal;
        this.descricao = descricao;
        this.ativo = ativo;
        this.inicio = inicio;
        this.fim = fim;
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

    public BigDecimal getValorMensal() {
        return valorMensal;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFim() {
        return fim;
    }
}
