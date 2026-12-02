package br.com.dio.livraria.model;

import java.math.BigDecimal;

/** Livro à venda, identificado por um SKU estável. */
public record Produto(String sku, String nome, BigDecimal preco) {
}
