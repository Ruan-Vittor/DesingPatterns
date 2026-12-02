package br.com.dio.livraria.observer;

import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.model.StatusPedido;

/** Observador que registra a transição no console da loja. */
public final class NotificadorConsole implements ObservadorPedido {

    @Override
    public void atualizar(Pedido pedido, StatusPedido statusAnterior, StatusPedido statusAtual) {
        System.out.printf("[Console] %s: %s -> %s%n", pedido.getProtocolo(), statusAnterior, statusAtual);
    }
}
