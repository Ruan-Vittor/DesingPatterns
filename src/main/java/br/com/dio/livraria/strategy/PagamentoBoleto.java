package br.com.dio.livraria.strategy;

import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.ReciboPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/** Boleto com vencimento três dias depois da emissão. */
public final class PagamentoBoleto implements EstrategiaPagamento {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public String nome() {
        return "Boleto";
    }

    @Override
    public ReciboPagamento pagar(BigDecimal valor) {
        String identificador = "BOL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        String vencimento = LocalDate.now().plusDays(3).format(DATA);
        String descricao = "%s de %s com vencimento em %s.".formatted(
                identificador, Moeda.formatar(valor), vencimento);
        return new ReciboPagamento(nome(), identificador, descricao);
    }
}
