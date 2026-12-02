package br.com.dio.livraria.chain;

import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.singleton.ConfiguracaoLoja;

import java.math.BigDecimal;
import java.util.Locale;

/** Primeiro elo: percentual do cupom informado no pedido. */
public final class DescontoCupom extends DescontoHandler {

    @Override
    protected void contribuir(Pedido pedido, ContextoDesconto contexto) {
        if (pedido.getCupom() == null || pedido.getCupom().isBlank()) {
            return;
        }
        BigDecimal taxa = ConfiguracaoLoja.getInstancia()
                .taxaCupom(pedido.getCupom())
                .orElseThrow(() -> new IllegalArgumentException("Cupom inválido: " + pedido.getCupom()));
        BigDecimal valor = Moeda.percentual(pedido.subtotal(), taxa);
        int percentual = taxa.movePointRight(2).intValue();
        contexto.acrescentar(valor, "Cupom %s (%d%%): %s".formatted(
                pedido.getCupom().trim().toUpperCase(Locale.ROOT),
                percentual,
                Moeda.formatar(valor)));
    }
}
