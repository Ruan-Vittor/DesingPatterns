package br.com.dio.livraria.model;

import java.math.BigDecimal;

/** Resultado de uma estratégia de frete: valor, prazo e texto para o cliente. */
public record CotacaoFrete(BigDecimal valor, int prazoDias, String descricao) {
}
