package br.com.dio.livraria.strategy;

import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.ReciboPagamento;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Cartão de crédito. O final 0000 simula uma recusa do emissor. */
public final class PagamentoCartao implements EstrategiaPagamento {

    private final String finais;
    private final int parcelas;

    public PagamentoCartao(String finais, int parcelas) {
        if (finais == null || !finais.matches("\\d{4}")) {
            throw new IllegalArgumentException("Informe os 4 últimos dígitos do cartão.");
        }
        if (parcelas < 1 || parcelas > 12) {
            throw new IllegalArgumentException("O cartão aceita de 1 a 12 parcelas.");
        }
        this.finais = finais;
        this.parcelas = parcelas;
    }

    @Override
    public String nome() {
        return "Cartão";
    }

    @Override
    public ReciboPagamento pagar(BigDecimal valor) {
        if ("0000".equals(finais)) {
            throw new IllegalStateException("Pagamento recusado pelo emissor do cartão final " + finais + ".");
        }
        BigDecimal parcela = valor.divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.HALF_UP);
        String condicao = parcelas == 1
                ? "à vista"
                : parcelas + "x de " + Moeda.formatar(parcela);
        String identificador = "CARD-" + finais;
        String descricao = "Cartão final %s, %s, total %s.".formatted(finais, condicao, Moeda.formatar(valor));
        return new ReciboPagamento(nome(), identificador, descricao);
    }
}
