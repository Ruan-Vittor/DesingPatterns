package br.com.dio.livraria;

import br.com.dio.livraria.builder.PedidoBuilder;
import br.com.dio.livraria.chain.CadeiaDescontos;
import br.com.dio.livraria.chain.ContextoDesconto;
import br.com.dio.livraria.factory.FreteFactory;
import br.com.dio.livraria.factory.MeioPagamento;
import br.com.dio.livraria.factory.PagamentoFactory;
import br.com.dio.livraria.factory.TipoFrete;
import br.com.dio.livraria.model.Cliente;
import br.com.dio.livraria.model.NivelFidelidade;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.singleton.ConfiguracaoLoja;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SingletonEDescontoTest {

    @Test
    void lazyHolderDevolveSempreAMesmaInstancia() throws InterruptedException {
        assertSame(ConfiguracaoLoja.getInstancia(), ConfiguracaoLoja.getInstancia());

        ExecutorService pool = Executors.newFixedThreadPool(16);
        Set<ConfiguracaoLoja> instancias = ConcurrentHashMap.newKeySet();
        CountDownLatch prontas = new CountDownLatch(16);
        for (int i = 0; i < 16; i++) {
            pool.submit(() -> {
                instancias.add(ConfiguracaoLoja.getInstancia());
                prontas.countDown();
            });
        }
        assertTrue(prontas.await(5, TimeUnit.SECONDS));
        pool.shutdown();
        assertEquals(1, instancias.size());
    }

    @Test
    void cupomEFidelidadeSomamAbaixoDoTeto() {
        ContextoDesconto contexto = aplicar("LIVRO10", "CC", 1);
        assertDinheiro("16.18", contexto.valor());
        String texto = contexto.explicacao();
        assertTrue(texto.indexOf("Cupom LIVRO10") < texto.indexOf("Fidelidade OURO"));
        assertTrue(!texto.contains("Teto"));
    }

    @Test
    void somaDosDescontosParaNoTetoDeVintePorCento() {
        Pedido pedido = new PedidoBuilder()
                .cliente(new Cliente("Carla Nunes", "carla.nunes@email.com", NivelFidelidade.OURO))
                .item("GOF", 2)
                .item("CC", 1)
                .cep("20040-020")
                .cupom("BEMVINDO")
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();

        ContextoDesconto contexto = new ContextoDesconto();
        CadeiaDescontos.padrao().aplicar(pedido, contexto);

        assertDinheiro("69.94", contexto.valor());
        String texto = contexto.explicacao();
        assertTrue(texto.indexOf("Cupom BEMVINDO") < texto.indexOf("Fidelidade OURO"));
        assertTrue(texto.indexOf("Fidelidade OURO") < texto.indexOf("Teto de 20%"));
    }

    private static ContextoDesconto aplicar(String cupom, String sku, int quantidade) {
        Pedido pedido = new PedidoBuilder()
                .cliente(new Cliente("Ana Lima", "ana.lima@email.com", NivelFidelidade.OURO))
                .item(sku, quantidade)
                .cep("01001-000")
                .cupom(cupom)
                .pagamento(PagamentoFactory.criar(MeioPagamento.PIX))
                .frete(FreteFactory.criar(TipoFrete.ECONOMICO))
                .build();
        ContextoDesconto contexto = new ContextoDesconto();
        CadeiaDescontos.padrao().aplicar(pedido, contexto);
        return contexto;
    }

    private static void assertDinheiro(String esperado, BigDecimal atual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(atual), () -> "esperado " + esperado + " mas foi " + atual);
    }
}
