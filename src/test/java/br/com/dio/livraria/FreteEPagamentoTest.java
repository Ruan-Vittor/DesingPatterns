package br.com.dio.livraria;

import br.com.dio.livraria.builder.PedidoBuilder;
import br.com.dio.livraria.factory.FreteFactory;
import br.com.dio.livraria.factory.MeioPagamento;
import br.com.dio.livraria.factory.PagamentoFactory;
import br.com.dio.livraria.factory.TipoFrete;
import br.com.dio.livraria.model.Cliente;
import br.com.dio.livraria.model.NivelFidelidade;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.strategy.EstrategiaFrete;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FreteEPagamentoTest {

    @Test
    void expressoCobraMaisQueOEconomicoERetiradaNaoCobra() {
        Pedido pedido = pedidoDeUmLivro(TipoFrete.ECONOMICO);
        assertDinheiro("14.90", FreteFactory.criar(TipoFrete.ECONOMICO).cotar(pedido).valor());
        assertDinheiro("29.90", FreteFactory.criar(TipoFrete.EXPRESSO).cotar(pedido).valor());
        assertDinheiro("0.00", FreteFactory.criar(TipoFrete.RETIRADA).cotar(pedido).valor());
    }

    @Test
    void economicoFicaGratisQuandoOLiquidoPassaDoLimite() {
        Pedido pedido = new PedidoBuilder()
                .cliente(ouro())
                .item("GOF", 2)
                .item("CC", 1)
                .cep("20040-020")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();
        pedido.definirDesconto(new BigDecimal("69.94"), "teste");

        var cotacao = FreteFactory.criar(TipoFrete.ECONOMICO).cotar(pedido);
        assertDinheiro("0.00", cotacao.valor());
        assertTrue(cotacao.descricao().contains("grátis"));
    }

    @Test
    void cartaoFinal0000ERecusadoEParcelasEntramNaDescricao() {
        var recusado = PagamentoFactory.cartao("0000", 1);
        assertThrows(IllegalStateException.class, () -> recusado.pagar(new BigDecimal("50.00")));

        var recibo = PagamentoFactory.cartao("4242", 3).pagar(new BigDecimal("90.00"));
        assertEquals("CARD-4242", recibo.identificador());
        assertTrue(recibo.descricao().contains("3x"));
    }

    @Test
    void fretesDeEntregaExigemEnderecoERetiradaNao() {
        assertTrue(FreteFactory.criar(TipoFrete.ECONOMICO).exigeEndereco());
        assertTrue(FreteFactory.criar(TipoFrete.EXPRESSO).exigeEndereco());
        EstrategiaFrete retirada = FreteFactory.criar(TipoFrete.RETIRADA);
        assertEquals(false, retirada.exigeEndereco());
    }

    private static Pedido pedidoDeUmLivro(TipoFrete tipo) {
        PedidoBuilder builder = new PedidoBuilder()
                .cliente(ouro())
                .item("EJ", 1)
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(tipo));
        if (FreteFactory.criar(tipo).exigeEndereco()) {
            builder.cep("01001-000");
        }
        return builder.build();
    }

    private static Cliente ouro() {
        return new Cliente("Ana Lima", "ana.lima@email.com", NivelFidelidade.OURO);
    }

    private static void assertDinheiro(String esperado, BigDecimal atual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(atual), () -> "esperado " + esperado + " mas foi " + atual);
    }
}
