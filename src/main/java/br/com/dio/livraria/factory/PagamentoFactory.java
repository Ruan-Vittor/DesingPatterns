package br.com.dio.livraria.factory;

import br.com.dio.livraria.strategy.EstrategiaPagamento;
import br.com.dio.livraria.strategy.PagamentoBoleto;
import br.com.dio.livraria.strategy.PagamentoCartao;
import br.com.dio.livraria.strategy.PagamentoPix;

/** Factory Method: o cliente pede um meio de pagamento e recebe a estratégia pronta. */
public final class PagamentoFactory {

    private PagamentoFactory() {
    }

    public static EstrategiaPagamento criar(MeioPagamento meio) {
        return switch (meio) {
            case PIX -> new PagamentoPix();
            case BOLETO -> new PagamentoBoleto();
            case CARTAO -> cartao("4242", 1);
        };
    }

    public static EstrategiaPagamento cartao(String finais, int parcelas) {
        return new PagamentoCartao(finais, parcelas);
    }
}
