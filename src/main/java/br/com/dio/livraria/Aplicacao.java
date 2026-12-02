package br.com.dio.livraria;

import br.com.dio.livraria.builder.PedidoBuilder;
import br.com.dio.livraria.facade.CheckoutFacade;
import br.com.dio.livraria.factory.FreteFactory;
import br.com.dio.livraria.factory.MeioPagamento;
import br.com.dio.livraria.factory.PagamentoFactory;
import br.com.dio.livraria.factory.TipoFrete;
import br.com.dio.livraria.model.Cliente;
import br.com.dio.livraria.model.NivelFidelidade;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.model.Produto;
import br.com.dio.livraria.singleton.CatalogoProdutos;
import br.com.dio.livraria.singleton.ConfiguracaoLoja;

/**
 * Demonstração do checkout da livraria Páginas &amp; Código.
 * Cada cenário exercita uma combinação dos padrões sem chamar os subsistemas direto.
 */
public final class Aplicacao {

    public static void main(String[] args) {
        ConfiguracaoLoja configuracao = ConfiguracaoLoja.getInstancia();
        CatalogoProdutos catalogo = CatalogoProdutos.getInstancia();
        CheckoutFacade checkout = new CheckoutFacade();

        imprimirCabecalho(configuracao, catalogo);
        finalizar(checkout, "1. PIX + frete expresso + cupom e fidelidade", pedidoExpresso());
        finalizar(checkout, "2. Boleto + retirada na loja, sem cupom", pedidoRetirada());
        finalizar(checkout, "3. Frete econômico grátis com desconto limitado ao teto", pedidoFreteGratis());
        tentar(checkout, "4. CEP que a base local não conhece", pedidoCepInvalido());
        int cleanCodeAntes = checkout.disponibilidade("CC");
        tentar(checkout, "5. Cartão recusado devolve o estoque", pedidoCartaoRecusado());
        System.out.println("Estoque de Clean Code: " + cleanCodeAntes + " antes da recusa, "
                + checkout.disponibilidade("CC") + " depois.");
        int javaEfetivoAntes = checkout.disponibilidade("EJ");
        tentar(checkout, "6. Quantidade acima do estoque de Java Efetivo", pedidoSemEstoque());
        System.out.println("Estoque de Java Efetivo: " + javaEfetivoAntes + " antes da tentativa, "
                + checkout.disponibilidade("EJ") + " depois.");
    }

    private static void imprimirCabecalho(ConfiguracaoLoja configuracao, CatalogoProdutos catalogo) {
        System.out.println("==============================================");
        System.out.println(configuracao.getNome() + " — checkout com padrões de projeto");
        System.out.println("Singleton único? " + (configuracao == ConfiguracaoLoja.getInstancia()));
        System.out.println("Frete econômico grátis a partir de R$ " + configuracao.getFreteGratisAPartirDe());
        int teto = configuracao.getTetoDesconto().movePointRight(2).intValue();
        System.out.println("Teto de desconto: " + teto + "%");
        System.out.println("Catálogo:");
        for (Produto produto : catalogo.listar()) {
            System.out.printf("  %s  %-22s R$ %s  (estoque %d)%n",
                    produto.sku(),
                    produto.nome(),
                    produto.preco(),
                    catalogo.estoqueInicial(produto.sku()));
        }
        System.out.println("==============================================");
    }

    private static void finalizar(CheckoutFacade checkout, String titulo, Pedido pedido) {
        System.out.println();
        System.out.println("--- " + titulo + " ---");
        Pedido pago = checkout.finalizar(pedido);
        System.out.println(pago.resumo());
    }

    private static void tentar(CheckoutFacade checkout, String titulo, Pedido pedido) {
        System.out.println();
        System.out.println("--- " + titulo + " ---");
        try {
            checkout.finalizar(pedido);
        } catch (CheckoutException excecao) {
            System.out.println(excecao.getMessage());
            System.out.println("Status final: " + pedido.getStatus());
        }
    }

    private static Pedido pedidoExpresso() {
        return new PedidoBuilder()
                .cliente(new Cliente("Ana Lima", "ana.lima@email.com", NivelFidelidade.OURO))
                .item("CC", 1)
                .item("GOF", 1)
                .cep("01001-000")
                .complemento("apto 12")
                .cupom("livro10")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.EXPRESSO))
                .build();
    }

    private static Pedido pedidoRetirada() {
        return new PedidoBuilder()
                .cliente(new Cliente("Bruno Dias", "bruno.dias@email.com", NivelFidelidade.BRONZE))
                .item("EJ", 1)
                .pagamento(PagamentoFactory.criar(MeioPagamento.BOLETO))
                .frete(FreteFactory.criar(TipoFrete.RETIRADA))
                .build();
    }

    private static Pedido pedidoFreteGratis() {
        return new PedidoBuilder()
                .cliente(new Cliente("Carla Nunes", "carla.nunes@email.com", NivelFidelidade.OURO))
                .item("GOF", 2)
                .item("CC", 1)
                .cep("20040-020")
                .cupom("BEMVINDO")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();
    }

    private static Pedido pedidoCepInvalido() {
        return new PedidoBuilder()
                .cliente(new Cliente("Diego Alves", "diego.alves@email.com", NivelFidelidade.PRATA))
                .item("CC", 1)
                .cep("99999-999")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();
    }

    private static Pedido pedidoCartaoRecusado() {
        return new PedidoBuilder()
                .cliente(new Cliente("Eva Martins", "eva.martins@email.com", NivelFidelidade.PRATA))
                .item("CC", 1)
                .cep("30130-010")
                .pagamento(PagamentoFactory.cartao("0000", 3))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();
    }

    private static Pedido pedidoSemEstoque() {
        return new PedidoBuilder()
                .cliente(new Cliente("Fabio Rocha", "fabio.rocha@email.com", NivelFidelidade.BRONZE))
                .item("EJ", 3)
                .pagamento(PagamentoFactory.cartao("4242", 2))
                .frete(FreteFactory.criar(TipoFrete.RETIRADA))
                .build();
    }

    private Aplicacao() {
    }
}
