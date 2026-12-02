package br.com.dio.livraria.strategy;

import br.com.dio.livraria.model.CotacaoFrete;
import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.Pedido;

/** O cliente busca o pedido na loja, então não há CEP nem custo de envio. */
public final class FreteRetirada implements EstrategiaFrete {

    @Override
    public String nome() {
        return "Retirada";
    }

    @Override
    public boolean exigeEndereco() {
        return false;
    }

    @Override
    public CotacaoFrete cotar(Pedido pedido) {
        return new CotacaoFrete(Moeda.ZERO, 0, "retirada na loja, sem custo");
    }
}
