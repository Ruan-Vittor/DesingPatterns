package br.com.dio.livraria.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** Operações e formatação de valores monetários em reais. */
public final class Moeda {

    public static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final NumberFormat FORMATO = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private Moeda() {
    }

    public static BigDecimal valor(String texto) {
        return new BigDecimal(texto).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal percentual(BigDecimal base, BigDecimal taxa) {
        return base.multiply(taxa).setScale(2, RoundingMode.HALF_UP);
    }

    public static synchronized String formatar(BigDecimal valor) {
        return FORMATO.format(valor);
    }
}
