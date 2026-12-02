package br.com.dio.livraria.model;

import java.math.BigDecimal;

/** Quantidade de um produto dentro do pedido. */
public record ItemPedido(Produto produto, int quantidade) {

    public ItemPedido {
        if (quantidade < 1) {
            throw new IllegalArgumentException("A quantidade deve ser positiva.");
        }
    }

    public BigDecimal subtotal() {
        return produto.preco().multiply(BigDecimal.valueOf(quantidade)).setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
