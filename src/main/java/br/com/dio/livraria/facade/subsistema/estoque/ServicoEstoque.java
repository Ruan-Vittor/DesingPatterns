package br.com.dio.livraria.facade.subsistema.estoque;

import br.com.dio.livraria.model.ItemPedido;
import br.com.dio.livraria.singleton.CatalogoProdutos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Subsistema de estoque. A reserva só acontece se todos os itens couberem. */
public final class ServicoEstoque {

    private final Map<String, Integer> disponibilidade = new HashMap<>();

    public ServicoEstoque(CatalogoProdutos catalogo) {
        catalogo.listar().forEach(produto ->
                disponibilidade.put(produto.sku(), catalogo.estoqueInicial(produto.sku())));
    }

    public void reservar(List<ItemPedido> itens) {
        for (ItemPedido item : itens) {
            int disponivel = disponibilidade.getOrDefault(item.produto().sku(), 0);
            if (item.quantidade() > disponivel) {
                throw new IllegalStateException("Estoque insuficiente para %s: solicitado %d, disponível %d.".formatted(
                        item.produto().nome(), item.quantidade(), disponivel));
            }
        }
        for (ItemPedido item : itens) {
            disponibilidade.compute(item.produto().sku(), (sku, atual) -> atual - item.quantidade());
        }
    }

    public void devolver(List<ItemPedido> itens) {
        for (ItemPedido item : itens) {
            disponibilidade.compute(item.produto().sku(), (sku, atual) ->
                    (atual == null ? 0 : atual) + item.quantidade());
        }
    }

    public int disponivel(String sku) {
        return disponibilidade.getOrDefault(sku, 0);
    }
}
