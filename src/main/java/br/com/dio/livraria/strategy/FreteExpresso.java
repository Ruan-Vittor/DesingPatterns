package br.com.dio.livraria.strategy;

import br.com.dio.livraria.model.CotacaoFrete;
import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.Pedido;

import java.math.BigDecimal;

/** Entrega no próximo dia útil. Não participa da promoção de frete grátis. */
public final class FreteExpresso implements EstrategiaFrete {

    @Override
    public String nome() {
        return "Expresso";
    }

    @Override
    public boolean exigeEndereco() {
        return true;
    }

    @Override
    public CotacaoFrete cotar(Pedido pedido) {
        int extras = Math.max(0, pedido.quantidadeItens() - 1);
        BigDecimal valor = Moeda.valor("29.90").add(Moeda.valor("7.00").multiply(BigDecimal.valueOf(extras)));
        return new CotacaoFrete(valor, 1, "em até 1 dia útil");
    }
}
