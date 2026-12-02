package br.com.dio.livraria.chain;

import br.com.dio.livraria.model.Moeda;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Acumulado que percorre a cadeia de descontos. */
public final class ContextoDesconto {

    private BigDecimal valor = Moeda.ZERO;
    private final List<String> motivos = new ArrayList<>();

    public void acrescentar(BigDecimal extra, String motivo) {
        valor = valor.add(extra).setScale(2, java.math.RoundingMode.HALF_UP);
        motivos.add(motivo);
    }

    public void limitar(BigDecimal teto, String motivo) {
        valor = teto.setScale(2, java.math.RoundingMode.HALF_UP);
        motivos.add(motivo);
    }

    public BigDecimal valor() {
        return valor;
    }

    public String explicacao() {
        return String.join("\n", motivos);
    }
}
