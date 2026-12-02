package br.com.dio.livraria.chain;

import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.singleton.ConfiguracaoLoja;

import java.math.BigDecimal;

/** Último elo: impede que a soma dos descontos passe do teto da loja. */
public final class DescontoTeto extends DescontoHandler {

    @Override
    protected void contribuir(Pedido pedido, ContextoDesconto contexto) {
        BigDecimal taxa = ConfiguracaoLoja.getInstancia().getTetoDesconto();
        BigDecimal limite = Moeda.percentual(pedido.subtotal(), taxa);
        if (contexto.valor().compareTo(limite) > 0) {
            int percentual = taxa.movePointRight(2).intValue();
            contexto.limitar(limite, "Teto de %d%% do subtotal: %s".formatted(percentual, Moeda.formatar(limite)));
        }
    }
}
