package br.com.dio.livraria.model;

import java.math.BigDecimal;

/** Faixa de fidelidade do cliente e a taxa de desconto correspondente. */
public enum NivelFidelidade {
    BRONZE(new BigDecimal("0.00")),
    PRATA(new BigDecimal("0.04")),
    OURO(new BigDecimal("0.08"));

    private final BigDecimal taxaDesconto;

    NivelFidelidade(BigDecimal taxaDesconto) {
        this.taxaDesconto = taxaDesconto;
    }

    public BigDecimal getTaxaDesconto() {
        return taxaDesconto;
    }
}
