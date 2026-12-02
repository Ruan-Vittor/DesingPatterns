package br.com.dio.livraria.facade;

import br.com.dio.livraria.CheckoutException;
import br.com.dio.livraria.chain.CadeiaDescontos;
import br.com.dio.livraria.chain.ContextoDesconto;
import br.com.dio.livraria.chain.DescontoHandler;
import br.com.dio.livraria.facade.subsistema.cep.ServicoCep;
import br.com.dio.livraria.facade.subsistema.estoque.ServicoEstoque;
import br.com.dio.livraria.facade.subsistema.fiscal.ServicoNotaFiscal;
import br.com.dio.livraria.model.CotacaoFrete;
import br.com.dio.livraria.model.Moeda;
import br.com.dio.livraria.model.Pedido;
import br.com.dio.livraria.model.ReciboPagamento;
import br.com.dio.livraria.model.StatusPedido;
import br.com.dio.livraria.observer.NotificadorConsole;
import br.com.dio.livraria.observer.NotificadorEmail;
import br.com.dio.livraria.observer.ObservadorPedido;
import br.com.dio.livraria.singleton.CatalogoProdutos;
import br.com.dio.livraria.singleton.ConfiguracaoLoja;

import java.util.List;

/**
 * Facade do checkout. A aplicação pede para finalizar um pedido e não
 * conversa com CEP, estoque, descontos, frete, pagamento ou nota fiscal.
 * Se algo falha depois da reserva, o estoque é devolvido e o pedido é cancelado.
 */
public final class CheckoutFacade {

    private final ServicoCep cep;
    private final ServicoEstoque estoque;
    private final ServicoNotaFiscal notaFiscal;
    private final DescontoHandler descontos;
    private final List<ObservadorPedido> observadores;

    public CheckoutFacade() {
        this(
                new ServicoCep(),
                new ServicoEstoque(CatalogoProdutos.getInstancia()),
                new ServicoNotaFiscal(),
                CadeiaDescontos.padrao(),
                List.of(new NotificadorConsole(), new NotificadorEmail()));
    }

    public CheckoutFacade(
            ServicoCep cep,
            ServicoEstoque estoque,
            ServicoNotaFiscal notaFiscal,
            DescontoHandler descontos,
            List<ObservadorPedido> observadores) {
        this.cep = cep;
        this.estoque = estoque;
        this.notaFiscal = notaFiscal;
        this.descontos = descontos;
        this.observadores = List.copyOf(observadores);
    }

    public Pedido finalizar(Pedido pedido) {
        validar(pedido);
        observadores.forEach(pedido::inscrever);
        pedido.alterarStatus(StatusPedido.PROCESSANDO);

        boolean reservado = false;
        try {
            if (pedido.getFrete().exigeEndereco()) {
                pedido.completarEndereco(cep.consultar(pedido.getEndereco().cep()));
            }
            estoque.reservar(pedido.getItens());
            reservado = true;

            ContextoDesconto contexto = new ContextoDesconto();
            descontos.aplicar(pedido, contexto);
            if (contexto.explicacao().isBlank()) {
                pedido.definirDesconto(Moeda.ZERO, "Nenhum desconto aplicável");
            } else {
                pedido.definirDesconto(contexto.valor(), contexto.explicacao());
            }

            CotacaoFrete cotacao = pedido.getFrete().cotar(pedido);
            pedido.definirFrete(cotacao.valor(), cotacao.descricao());

            ReciboPagamento recibo = pedido.getPagamento().pagar(pedido.total());
            pedido.definirRecibo(recibo);
            pedido.definirNotaFiscal(notaFiscal.emitir(pedido));
            pedido.alterarStatus(StatusPedido.PAGO);
            return pedido;
        } catch (RuntimeException falha) {
            if (reservado) {
                estoque.devolver(pedido.getItens());
            }
            pedido.alterarStatus(StatusPedido.CANCELADO);
            if (falha instanceof CheckoutException checkout) {
                throw checkout;
            }
            throw new CheckoutException("Checkout não concluído: " + falha.getMessage(), falha);
        }
    }

    public int disponibilidade(String sku) {
        return estoque.disponivel(sku);
    }

    private void validar(Pedido pedido) {
        if (pedido.getStatus() != StatusPedido.RASCUNHO) {
            throw new CheckoutException("Pedido já foi submetido ao checkout.");
        }
        if (pedido.getItens().isEmpty()) {
            throw new CheckoutException("O pedido não possui itens.");
        }
        if (pedido.getCliente() == null || pedido.getPagamento() == null || pedido.getFrete() == null) {
            throw new CheckoutException("Cliente, pagamento e frete são obrigatórios.");
        }
        if (pedido.getFrete().exigeEndereco() && pedido.getEndereco() == null) {
            throw new CheckoutException("Informe o CEP de entrega.");
        }
        if (pedido.getCupom() != null
                && ConfiguracaoLoja.getInstancia().taxaCupom(pedido.getCupom()).isEmpty()) {
            throw new CheckoutException("Cupom inválido: " + pedido.getCupom());
        }
    }
}
