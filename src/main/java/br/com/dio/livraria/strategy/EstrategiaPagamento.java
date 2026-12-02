package br.com.dio.livraria.strategy;

import br.com.dio.livraria.model.ReciboPagamento;

import java.math.BigDecimal;

/**
 * Strategy de pagamento. O checkout conhece só esta interface;
 * PIX, cartão e boleto variam sem alterar a fachada.
 */
public interface EstrategiaPagamento {

    String nome();

    ReciboPagamento pagar(BigDecimal valor);
}
