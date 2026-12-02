package br.com.dio.livraria.model;

import br.com.dio.livraria.observer.ObservadorPedido;
import br.com.dio.livraria.strategy.EstrategiaFrete;
import br.com.dio.livraria.strategy.EstrategiaPagamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido em montagem e depois submetido ao checkout.
 * O status notifica os observadores inscritos a cada transição.
 */
public final class Pedido {

    private final String protocolo;
    private final Cliente cliente;
    private final List<ItemPedido> itens;
    private final String cupom;
    private final EstrategiaPagamento pagamento;
    private final EstrategiaFrete frete;
    private Endereco endereco;
    private BigDecimal desconto = Moeda.ZERO;
    private String explicacaoDesconto = "";
    private BigDecimal valorFrete = Moeda.ZERO;
    private String descricaoFrete = "";
    private ReciboPagamento recibo;
    private String notaFiscal;
    private StatusPedido status = StatusPedido.RASCUNHO;
    private final List<ObservadorPedido> observadores = new ArrayList<>();

    public Pedido(
            String protocolo,
            Cliente cliente,
            List<ItemPedido> itens,
            Endereco endereco,
            String cupom,
            EstrategiaPagamento pagamento,
            EstrategiaFrete frete) {
        this.protocolo = protocolo;
        this.cliente = cliente;
        this.itens = List.copyOf(itens);
        this.endereco = endereco;
        this.cupom = cupom;
        this.pagamento = pagamento;
        this.frete = frete;
    }

    public void inscrever(ObservadorPedido observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void alterarStatus(StatusPedido novo) {
        StatusPedido anterior = this.status;
        if (anterior == novo) {
            return;
        }
        this.status = novo;
        for (ObservadorPedido observador : List.copyOf(observadores)) {
            observador.atualizar(this, anterior, novo);
        }
    }

    public void completarEndereco(Endereco consulta) {
        String complemento = endereco == null ? null : endereco.complemento();
        this.endereco = new Endereco(
                consulta.cep(),
                consulta.logradouro(),
                consulta.bairro(),
                consulta.cidade(),
                consulta.uf(),
                complemento);
    }

    public void definirDesconto(BigDecimal desconto, String explicacao) {
        this.desconto = desconto.setScale(2, RoundingMode.HALF_UP);
        this.explicacaoDesconto = explicacao == null ? "" : explicacao;
    }

    public void definirFrete(BigDecimal valor, String descricao) {
        this.valorFrete = valor.setScale(2, RoundingMode.HALF_UP);
        this.descricaoFrete = descricao == null ? "" : descricao;
    }

    public void definirRecibo(ReciboPagamento recibo) {
        this.recibo = recibo;
    }

    public void definirNotaFiscal(String notaFiscal) {
        this.notaFiscal = notaFiscal;
    }

    public BigDecimal subtotal() {
        return itens.stream()
                .map(ItemPedido::subtotal)
                .reduce(Moeda.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal total() {
        return subtotal().subtract(desconto).add(valorFrete).setScale(2, RoundingMode.HALF_UP);
    }

    public int quantidadeItens() {
        return itens.stream().mapToInt(ItemPedido::quantidade).sum();
    }

    public String resumo() {
        StringBuilder texto = new StringBuilder();
        texto.append("Protocolo: ").append(protocolo).append(System.lineSeparator());
        texto.append("Cliente: ")
                .append(cliente.nome())
                .append(" (")
                .append(cliente.fidelidade())
                .append(")")
                .append(System.lineSeparator());
        texto.append("Itens:").append(System.lineSeparator());
        for (ItemPedido item : itens) {
            texto.append("  - ")
                    .append(item.quantidade())
                    .append("x ")
                    .append(item.produto().nome())
                    .append(" = ")
                    .append(Moeda.formatar(item.subtotal()))
                    .append(System.lineSeparator());
        }
        texto.append("Subtotal: ").append(Moeda.formatar(subtotal())).append(System.lineSeparator());
        texto.append("Descontos: -").append(Moeda.formatar(desconto)).append(System.lineSeparator());
        if (!explicacaoDesconto.isBlank()) {
            for (String linha : explicacaoDesconto.split("\n")) {
                texto.append("    · ").append(linha).append(System.lineSeparator());
            }
        }
        texto.append("Frete (").append(frete.nome()).append("): ")
                .append(Moeda.formatar(valorFrete));
        if (!descricaoFrete.isBlank()) {
            texto.append(" — ").append(descricaoFrete);
        }
        texto.append(System.lineSeparator());
        texto.append("Total: ").append(Moeda.formatar(total())).append(System.lineSeparator());
        texto.append("Pagamento: ")
                .append(recibo == null ? "pendente" : recibo.descricao())
                .append(System.lineSeparator());
        texto.append("Nota fiscal: ")
                .append(notaFiscal == null ? "não emitida" : notaFiscal)
                .append(System.lineSeparator());
        texto.append("Status: ").append(status).append(System.lineSeparator());
        if (endereco != null && endereco.logradouro() != null) {
            texto.append("Entrega: ").append(endereco.resumo()).append(System.lineSeparator());
        } else if (frete != null && !frete.exigeEndereco()) {
            texto.append("Entrega: retirada na loja").append(System.lineSeparator());
        }
        return texto.toString();
    }

    public String getProtocolo() {
        return protocolo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public String getCupom() {
        return cupom;
    }

    public EstrategiaPagamento getPagamento() {
        return pagamento;
    }

    public EstrategiaFrete getFrete() {
        return frete;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public String getExplicacaoDesconto() {
        return explicacaoDesconto;
    }

    public BigDecimal getValorFrete() {
        return valorFrete;
    }

    public ReciboPagamento getRecibo() {
        return recibo;
    }

    public String getNotaFiscal() {
        return notaFiscal;
    }

    public StatusPedido getStatus() {
        return status;
    }
}
