package br.com.dio.livraria.model;

/** Comprador da livraria. */
public record Cliente(String nome, String email, NivelFidelidade fidelidade) {
}
