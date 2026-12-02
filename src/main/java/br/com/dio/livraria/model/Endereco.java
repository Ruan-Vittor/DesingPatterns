package br.com.dio.livraria.model;

/** Endereço de entrega. Logradouro e cidade são preenchidos pela consulta de CEP. */
public record Endereco(
        String cep,
        String logradouro,
        String bairro,
        String cidade,
        String uf,
        String complemento) {

    public static Endereco apenasCep(String cep, String complemento) {
        return new Endereco(cep, null, null, null, null, complemento);
    }

    public String resumo() {
        String linha = "%s - %s, %s/%s".formatted(logradouro, bairro, cidade, uf);
        if (complemento != null && !complemento.isBlank()) {
            linha = linha + " (" + complemento + ")";
        }
        return cep + " | " + linha;
    }
}
