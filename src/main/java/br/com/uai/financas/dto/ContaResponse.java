package br.com.uai.financas.dto;

import java.math.BigDecimal;

public class ContaResponse {

    private Long id;
    private String nome;
    private String tipo;
    private BigDecimal saldo;
    private Long usuarioId;

    public ContaResponse(Long id, String nome, String tipo, BigDecimal saldo, Long usuarioId) {
        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.saldo = saldo;
        this.usuarioId = usuarioId;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }
}
