package br.com.dio.livraria.strategy;

import br.com.dio.livraria.model.CotacaoFrete;
import br.com.dio.livraria.model.Pedido;

/**
 * Strategy de frete. A cotação usa o subtotal já com desconto,
 * então a fachada aplica a cadeia de descontos antes de cotar.
 */
public interface EstrategiaFrete {

    String nome();

    boolean exigeEndereco();

    CotacaoFrete cotar(Pedido pedido);
}
