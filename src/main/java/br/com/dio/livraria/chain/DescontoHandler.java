package br.com.dio.livraria.chain;

import br.com.dio.livraria.model.Pedido;

/**
 * Chain of Responsibility. Cada elo decide a sua parte do desconto
 * e encaminha o contexto ao próximo, sem conhecer o restante da cadeia.
 */
public abstract class DescontoHandler {

    private DescontoHandler proximo;

    public DescontoHandler encadear(DescontoHandler proximo) {
        this.proximo = proximo;
        return proximo;
    }

    public final void aplicar(Pedido pedido, ContextoDesconto contexto) {
        contribuir(pedido, contexto);
        if (proximo != null) {
            proximo.aplicar(pedido, contexto);
        }
    }

    protected abstract void contribuir(Pedido pedido, ContextoDesconto contexto);
}
