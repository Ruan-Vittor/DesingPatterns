package br.com.dio.livraria.singleton;

import br.com.dio.livraria.model.Produto;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Singleton eager: o catálogo existe assim que a classe é carregada,
 * porque a loja já nasce com os livros e o estoque inicial conhecidos.
 */
public final class CatalogoProdutos {

    private static final CatalogoProdutos INSTANCIA = new CatalogoProdutos();

    private final Map<String, Produto> produtos = new LinkedHashMap<>();
    private final Map<String, Integer> estoqueInicial = new LinkedHashMap<>();

    private CatalogoProdutos() {
        registrar(new Produto("CC", "Clean Code", new BigDecimal("89.90")), 8);
        registrar(new Produto("GOF", "Padrões de Projeto", new BigDecimal("129.90")), 5);
        registrar(new Produto("EJ", "Java Efetivo", new BigDecimal("99.90")), 2);
    }

    public static CatalogoProdutos getInstancia() {
        return INSTANCIA;
    }

    private void registrar(Produto produto, int quantidadeInicial) {
        produtos.put(produto.sku(), produto);
        estoqueInicial.put(produto.sku(), quantidadeInicial);
    }

    public Produto buscar(String sku) {
        Produto produto = produtos.get(sku);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado: " + sku);
        }
        return produto;
    }

    public int estoqueInicial(String sku) {
        return estoqueInicial.getOrDefault(sku, 0);
    }

    public List<Produto> listar() {
        return List.copyOf(produtos.values());
    }

    public Map<String, Integer> estoqueInicial() {
        return Collections.unmodifiableMap(estoqueInicial);
    }
}
