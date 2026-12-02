package br.com.dio.livraria.observer;

import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.model.StatusPedido;

/** Observador que simula o envio de um e-mail ao cliente. */
public final class NotificadorEmail implements ObservadorPedido {

    @Override
    public void atualizar(Pedido pedido, StatusPedido statusAnterior, StatusPedido statusAtual) {
        System.out.printf(
                "[E-mail] Para %s: o pedido %s mudou de %s para %s.%n",
                pedido.getCliente().email(),
                pedido.getProtocolo(),
                statusAnterior,
                statusAtual);
    }
}
