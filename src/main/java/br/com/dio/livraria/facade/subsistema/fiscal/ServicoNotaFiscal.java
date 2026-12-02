package br.com.dio.livraria.facade.subsistema.fiscal;

import br.com.dio.livraria.model.Pedido;

import java.util.concurrent.atomic.AtomicLong;

/** Subsistema fiscal. Emite um número de nota simples para o pedido pago. */
public final class ServicoNotaFiscal {

    private final AtomicLong sequencia = new AtomicLong();

    public String emitir(Pedido pedido) {
        long numero = sequencia.incrementAndGet();
        return "NF-%06d".formatted(numero);
    }
}
