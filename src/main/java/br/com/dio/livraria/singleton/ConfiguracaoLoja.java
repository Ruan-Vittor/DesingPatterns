package br.com.dio.livraria.singleton;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Singleton no estilo lazy holder (initialization-on-demand holder).
 * A classe interna só é carregada na primeira chamada de {@link #getInstancia()},
 * e a JVM garante que essa carga aconteça uma única vez, sem sincronização explícita.
 * Regras da loja ficam aqui porque precisam ser as mesmas para todo o checkout.
 */
public final class ConfiguracaoLoja {

    private final String nome = "Páginas & Código";
    private final String chavePix = "paginas.codigo@livraria.com.br";
    private final BigDecimal freteGratisAPartirDe = new BigDecimal("250.00");
    private final BigDecimal tetoDesconto = new BigDecimal("0.20");
    private final Map<String, BigDecimal> cupons = Map.of(
            "LIVRO10", new BigDecimal("0.10"),
            "BEMVINDO", new BigDecimal("0.15"));
    private final AtomicLong sequenciaPedidos = new AtomicLong();

    private ConfiguracaoLoja() {
    }

    private static final class Holder {
        private static final ConfiguracaoLoja INSTANCIA = new ConfiguracaoLoja();
    }

    public static ConfiguracaoLoja getInstancia() {
        return Holder.INSTANCIA;
    }

    public String novoProtocolo() {
        long numero = sequenciaPedidos.incrementAndGet();
        return "PED-%04d".formatted(numero);
    }

    public Optional<BigDecimal> taxaCupom(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(cupons.get(codigo.trim().toUpperCase(Locale.ROOT)));
    }

    public String getNome() {
        return nome;
    }

    public String getChavePix() {
        return chavePix;
    }

    public BigDecimal getFreteGratisAPartirDe() {
        return freteGratisAPartirDe;
    }

    public BigDecimal getTetoDesconto() {
        return tetoDesconto;
    }
}
