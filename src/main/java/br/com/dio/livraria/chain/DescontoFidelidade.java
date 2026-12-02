package br.com.dio.livraria.chain;

import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.NivelFidelidade;
import br.com.dio.livraria.model.Pedido;

import java.math.BigDecimal;

/** Segundo elo: desconto de acordo com o nível de fidelidade do cliente. */
public final class DescontoFidelidade extends DescontoHandler {

    @Override
    protected void contribuir(Pedido pedido, ContextoDesconto contexto) {
        NivelFidelidade nivel = pedido.getCliente().fidelidade();
        if (nivel.getTaxaDesconto().signum() == 0) {
            return;
        }
        BigDecimal valor = Moeda.percentual(pedido.subtotal(), nivel.getTaxaDesconto());
        int percentual = nivel.getTaxaDesconto().movePointRight(2).intValue();
        contexto.acrescentar(valor, "Fidelidade %s (%d%%): %s".formatted(
                nivel, percentual, Moeda.formatar(valor)));
    }
}
