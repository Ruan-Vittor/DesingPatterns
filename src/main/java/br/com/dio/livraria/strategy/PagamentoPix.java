package br.com.dio.livraria.strategy;

import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.ReciboPagamento;
import br.com.dio.livraria.singleton.ConfiguracaoLoja;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

/** Pagamento instantâneo. A chave PIX vem da configuração única da loja. */
public final class PagamentoPix implements EstrategiaPagamento {

    @Override
    public String nome() {
        return "PIX";
    }

    @Override
    public ReciboPagamento pagar(BigDecimal valor) {
        String identificador = "PIX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        String descricao = "%s de %s confirmado. Chave: %s".formatted(
                identificador,
                Moeda.formatar(valor),
                ConfiguracaoLoja.getInstancia().getChavePix());
        return new ReciboPagamento(nome(), identificador, descricao);
    }
}
