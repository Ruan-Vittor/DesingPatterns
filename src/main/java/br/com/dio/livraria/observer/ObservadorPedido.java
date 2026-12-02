package br.com.dio.livraria.observer;

import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.model.StatusPedido;

/** Observer avisado sempre que o status do pedido muda. */
public interface ObservadorPedido {

    void atualizar(Pedido pedido, StatusPedido statusAnterior, StatusPedido statusAtual);
}
