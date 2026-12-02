package br.com.dio.livraria.strategy;

import br.com.dio.livraria.model.CotacaoFrete;
import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.singleton.ConfiguracaoLoja;

import java.math.BigDecimal;

/** Entrega em até cinco dias úteis, grátis acima do valor configurado na loja. */
public final class FreteEconomico implements EstrategiaFrete {

    @Override
    public String nome() {
        return "Econômico";
    }

    @Override
    public boolean exigeEndereco() {
        return true;
    }

    @Override
    public CotacaoFrete cotar(Pedido pedido) {
        BigDecimal liquido = pedido.subtotal().subtract(pedido.getDesconto());
        BigDecimal limite = ConfiguracaoLoja.getInstancia().getFreteGratisAPartirDe();
        if (liquido.compareTo(limite) >= 0) {
            return new CotacaoFrete(
                    Moeda.ZERO,
                    5,
                    "grátis acima de " + Moeda.formatar(limite) + ", em até 5 dias úteis");
        }
        int extras = Math.max(0, pedido.quantidadeItens() - 1);
        BigDecimal valor = Moeda.valor("14.90").add(Moeda.valor("4.00").multiply(BigDecimal.valueOf(extras)));
        return new CotacaoFrete(valor, 5, "em até 5 dias úteis");
    }
}
