# Páginas & Código

Checkout de uma livraria feito para o desafio de **Padrões de Projeto com Java** da DIO. O domínio é novo: em vez de repetir o robô e a fachada de CEP do laboratório, os mesmos padrões resolvem um pedido de verdade, do carrinho até a nota fiscal.

A aplicação cliente só monta o pedido e chama `CheckoutFacade.finalizar`. CEP, estoque, descontos, frete, pagamento e nota fiscal ficam atrás dessa fachada.

## Padrões

| Padrão | Onde está | Papel neste projeto |
| --- | --- | --- |
| Singleton | `singleton/ConfiguracaoLoja` (lazy holder) e `singleton/CatalogoProdutos` (eager) | Uma configuração e um catálogo para toda a loja |
| Strategy | `strategy` | PIX, cartão e boleto; frete econômico, expresso e retirada |
| Facade | `facade/CheckoutFacade` | Uma operação de finalizar que esconde os subsistemas |
| Chain of Responsibility | `chain` | Cupom, depois fidelidade, depois o teto de 20% |
| Builder | `builder/PedidoBuilder` | Monta o pedido e soma quantidades do mesmo livro |
| Factory Method | `factory` | Cria a estratégia a partir do meio de pagamento ou do tipo de frete |
| Observer | `observer` | Console e e-mail reagem à troca de status |

O laboratório de Java puro mostra o Singleton de três jeitos (preguiçoso, eager e lazy holder), o Strategy no comportamento do robô e a Facade em cima de CRM e CEP. Aqui o lazy holder e o eager continuam, o Strategy virou pagamento e frete, e a Facade virou o checkout. A cadeia de descontos entra como evolução pedida pelo desafio.

## Fluxo do checkout

```mermaid
flowchart TD
    app[Aplicacao] --> builder[PedidoBuilder]
    builder --> facade[CheckoutFacade]
    facade --> cep[ServicoCep]
    facade --> estoque[ServicoEstoque]
    facade --> cadeia[Cadeia de descontos]
    facade --> frete[Strategy de frete]
    facade --> pagamento[Strategy de pagamento]
    facade --> nota[ServicoNotaFiscal]
    facade --> obs[Observadores]
```

Se o pagamento ou outro passo falha depois da reserva, a fachada devolve os livros ao estoque e marca o pedido como `CANCELADO`.

## Regras de negócio

- Cupom `LIVRO10`: 10% sobre o subtotal. Cupom `BEMVINDO`: 15%.
- Fidelidade: ouro 8%, prata 4%, bronze sem desconto.
- A soma dos descontos não passa de 20% do subtotal.
- Frete econômico: R$ 14,90 mais R$ 4,00 por exemplar extra. Grátis quando o valor líquido chega a R$ 250,00. Prazo de 5 dias úteis.
- Frete expresso: R$ 29,90 mais R$ 7,00 por exemplar extra. Prazo de 1 dia útil.
- Retirada na loja: sem custo e sem CEP.
- Cartão com final `0000` é recusado. O estoque inicial de *Java Efetivo* é 2.

CEPs de demonstração, no formato `00000-000` ou só dígitos: `01001-000`, `20040-020`, `30130-010`, `40020-000`, `80010-000` e `90010-000`.

## Como executar

Requer JDK 17 ou superior e Maven.

```bash
mvn test
mvn -q compile exec:java
```

`mvn test` cobre o Singleton entre threads, a cadeia de descontos, as três estratégias de frete, a recusa do cartão e a fachada (sucesso, frete grátis, CEP desconhecido, cupom inválido, compensação de estoque).

`mvn -q compile exec:java` roda seis cenários no console: compra com PIX e frete expresso, boleto com retirada, frete grátis com teto de desconto, CEP inexistente, cartão recusado e estoque insuficiente.
