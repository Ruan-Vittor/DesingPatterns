package br.com.dio.livraria.builder;

import br.com.dio.livraria.model.Cliente;
import br.com.dio.livraria.model.Endereco;
import br.com.dio.livraria.model.ItemPedido;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.model.Produto;
import br.com.dio.livraria.singleton.CatalogoProdutos;
import br.com.dio.livraria.singleton.ConfiguracaoLoja;
import br.com.dio.livraria.strategy.EstrategiaFrete;
import br.com.dio.livraria.strategy.EstrategiaPagamento;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builder do pedido. Quantidades do mesmo SKU são somadas,
 * e o {@code build} só devolve o objeto quando a estrutura mínima está completa.
 * Cupom inexistente e CEP desconhecido ficam para a fachada, que aplica a regra de negócio.
 */
public final class PedidoBuilder {

    private Cliente cliente;
    private final Map<String, Integer> quantidades = new LinkedHashMap<>();
    private String cep;
    private String complemento;
    private String cupom;
    private EstrategiaPagamento pagamento;
    private EstrategiaFrete frete;

    public PedidoBuilder cliente(Cliente cliente) {
        this.cliente = cliente;
        return this;
    }

    public PedidoBuilder item(String sku, int quantidade) {
        if (quantidade < 1) {
            throw new IllegalArgumentException("A quantidade deve ser positiva.");
        }
        CatalogoProdutos.getInstancia().buscar(sku);
        quantidades.merge(sku, quantidade, Integer::sum);
        return this;
    }

    public PedidoBuilder cep(String cep) {
        this.cep = cep;
        return this;
    }

    public PedidoBuilder complemento(String complemento) {
        this.complemento = complemento;
        return this;
    }

    public PedidoBuilder cupom(String cupom) {
        this.cupom = cupom == null || cupom.isBlank() ? null : cupom.trim();
        return this;
    }

    public PedidoBuilder pagamento(EstrategiaPagamento pagamento) {
        this.pagamento = pagamento;
        return this;
    }

    public PedidoBuilder frete(EstrategiaFrete frete) {
        this.frete = frete;
        return this;
    }

    public Pedido build() {
        if (cliente == null) {
            throw new IllegalStateException("Informe o cliente do pedido.");
        }
        if (quantidades.isEmpty()) {
            throw new IllegalStateException("Informe ao menos um item.");
        }
        if (pagamento == null || frete == null) {
            throw new IllegalStateException("Informe o pagamento e o frete.");
        }
        Endereco endereco = null;
        if (frete.exigeEndereco()) {
            if (cep == null || cep.isBlank()) {
                throw new IllegalStateException("Informe o CEP de entrega.");
            }
            endereco = Endereco.apenasCep(cep.trim(), complemento);
        }

        CatalogoProdutos catalogo = CatalogoProdutos.getInstancia();
        List<ItemPedido> itens = new ArrayList<>();
        quantidades.forEach((sku, quantidade) -> {
            Produto produto = catalogo.buscar(sku);
            itens.add(new ItemPedido(produto, quantidade));
        });

        return new Pedido(
                ConfiguracaoLoja.getInstancia().novoProtocolo(),
                cliente,
                itens,
                endereco,
                cupom,
                pagamento,
                frete);
    }
}
