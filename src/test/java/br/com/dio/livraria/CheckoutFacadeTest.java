package br.com.dio.livraria;

import br.com.dio.livraria.builder.PedidoBuilder;
import br.com.dio.livraria.chain.CadeiaDescontos;
import br.com.dio.livraria.facade.CheckoutFacade;
import br.com.dio.livraria.facade.subsistema.cep.ServicoCep;
import br.com.dio.livraria.facade.subsistema.estoque.ServicoEstoque;
import br.com.dio.livraria.facade.subsistema.fiscal.ServicoNotaFiscal;
import br.com.dio.livraria.factory.FreteFactory;
import br.com.dio.livraria.factory.MeioPagamento;
import br.com.dio.livraria.factory.PagamentoFactory;
import br.com.dio.livraria.factory.TipoFrete;
import br.com.dio.livraria.model.Cliente;
import br.com.dio.livraria.model.NivelFidelidade;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.model.StatusPedido;
import br.com.dio.livraria.observer.ObservadorPedido;
import br.com.dio.livraria.singleton.CatalogoProdutos;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckoutFacadeTest {

    @Test
    void finalizaPixComDescontoFreteENota() {
        List<StatusPedido> transicoes = new ArrayList<>();
        CheckoutFacade checkout = facade(transicoes);

        Pedido pedido = new PedidoBuilder()
                .cliente(new Cliente("Ana Lima", "ana.lima@email.com", NivelFidelidade.OURO))
                .item("CC", 1)
                .cep("01001-000")
                .complemento("apto 12")
                .cupom("LIVRO10")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();

        checkout.finalizar(pedido);

        assertDinheiro("16.18", pedido.getDesconto());
        assertDinheiro("14.90", pedido.getValorFrete());
        assertDinheiro("88.62", pedido.total());
        assertEquals(StatusPedido.PAGO, pedido.getStatus());
        assertTrue(pedido.getNotaFiscal().startsWith("NF-"));
        assertTrue(pedido.getRecibo().descricao().contains("PIX-"));
        assertTrue(pedido.getEndereco().resumo().contains("São Paulo"));
        assertTrue(pedido.getEndereco().resumo().contains("apto 12"));
        assertEquals(List.of(StatusPedido.PROCESSANDO, StatusPedido.PAGO), transicoes);
        assertEquals(7, checkout.disponibilidade("CC"));
    }

    @Test
    void freteEconomicoZeraQuandoODescontoAindaDeixaOPedidoAcimaDoLimite() {
        CheckoutFacade checkout = facade(new ArrayList<>());
        Pedido pedido = new PedidoBuilder()
                .cliente(new Cliente("Carla Nunes", "carla.nunes@email.com", NivelFidelidade.OURO))
                .item("GOF", 2)
                .item("CC", 1)
                .cep("20040-020")
                .cupom("BEMVINDO")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();

        checkout.finalizar(pedido);

        assertDinheiro("69.94", pedido.getDesconto());
        assertDinheiro("0.00", pedido.getValorFrete());
        assertDinheiro("279.76", pedido.total());
        assertTrue(pedido.getExplicacaoDesconto().contains("Teto de 20%"));
    }

    @Test
    void cepDesconhecidoCancelaSemConsumirEstoque() {
        CheckoutFacade checkout = facade(new ArrayList<>());
        Pedido pedido = new PedidoBuilder()
                .cliente(new Cliente("Diego Alves", "diego.alves@email.com", NivelFidelidade.PRATA))
                .item("CC", 1)
                .cep("99999-999")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();

        CheckoutException erro = assertThrows(CheckoutException.class, () -> checkout.finalizar(pedido));

        assertTrue(erro.getMessage().contains("99999-999"));
        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        assertEquals(8, checkout.disponibilidade("CC"));
    }

    @Test
    void cupomInvalidoNemChegaAProcessar() {
        CheckoutFacade checkout = facade(new ArrayList<>());
        Pedido pedido = new PedidoBuilder()
                .cliente(new Cliente("Ana Lima", "ana.lima@email.com", NivelFidelidade.OURO))
                .item("CC", 1)
                .cep("01001-000")
                .cupom("NAOEXISTE")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();

        assertThrows(CheckoutException.class, () -> checkout.finalizar(pedido));
        assertEquals(StatusPedido.RASCUNHO, pedido.getStatus());
        assertEquals(8, checkout.disponibilidade("CC"));
    }

    @Test
    void cartaoRecusadoDevolveAReserva() {
        CheckoutFacade checkout = facade(new ArrayList<>());
        Pedido pedido = new PedidoBuilder()
                .cliente(new Cliente("Eva Martins", "eva.martins@email.com", NivelFidelidade.PRATA))
                .item("CC", 1)
                .cep("30130-010")
                .pagamento(PagamentoFactory.cartao("0000", 3))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();

        assertThrows(CheckoutException.class, () -> checkout.finalizar(pedido));
        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        assertEquals(8, checkout.disponibilidade("CC"));
    }

    @Test
    void estoqueInsuficienteNaoReservaParcialmente() {
        CheckoutFacade checkout = facade(new ArrayList<>());
        Pedido pedido = new PedidoBuilder()
                .cliente(new Cliente("Fabio Rocha", "fabio.rocha@email.com", NivelFidelidade.BRONZE))
                .item("EJ", 3)
                .pagamento(PagamentoFactory.cartao("4242", 2))
                .frete(FreteFactory.criar(TipoFrete.RETIRADA))
                .build();

        CheckoutException erro = assertThrows(CheckoutException.class, () -> checkout.finalizar(pedido));
        assertTrue(erro.getMessage().contains("Estoque insuficiente"));
        assertEquals(2, checkout.disponibilidade("EJ"));
    }

    private static CheckoutFacade facade(List<StatusPedido> transicoes) {
        ObservadorPedido observador = (pedido, anterior, atual) -> transicoes.add(atual);
        return new CheckoutFacade(
                new ServicoCep(),
                new ServicoEstoque(CatalogoProdutos.getInstancia()),
                new ServicoNotaFiscal(),
                CadeiaDescontos.padrao(),
                List.of(observador));
    }

    private static void assertDinheiro(String esperado, BigDecimal atual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(atual), () -> "esperado " + esperado + " mas foi " + atual);
    }
}
