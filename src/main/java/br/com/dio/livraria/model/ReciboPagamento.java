package br.com.dio.livraria.model;

/** Confirmação devolvida por uma estratégia de pagamento. */
public record ReciboPagamento(String meio, String identificador, String descricao) {
}
