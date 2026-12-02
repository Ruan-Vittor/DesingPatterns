package br.com.dio.livraria.model;

/** Ciclo de vida visível de um pedido durante o checkout. */
public enum StatusPedido {
    RASCUNHO,
    PROCESSANDO,
    PAGO,
    CANCELADO
}
