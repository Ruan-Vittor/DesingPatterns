package br.com.dio.livraria;

/** Falha de regra de negócio durante a montagem ou a finalização do pedido. */
public final class CheckoutException extends RuntimeException {

    public CheckoutException(String message) {
        super(message);
    }

    public CheckoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
