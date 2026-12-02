package br.com.dio.livraria.facade.subsistema.cep;

import br.com.dio.livraria.model.Endereco;

import java.util.Map;

/**
 * Subsistema de CEP. A base é local para o projeto rodar sem internet;
 * a fachada é o único ponto que conversa com ele, no mesmo papel da CepApi do laboratório.
 */
public final class ServicoCep {

    private final Map<String, Endereco> base = Map.of(
            "01001000", new Endereco("01001-000", "Praça da Sé", "Sé", "São Paulo", "SP", null),
            "20040020", new Endereco("20040-020", "Avenida Rio Branco", "Centro", "Rio de Janeiro", "RJ", null),
            "30130010", new Endereco("30130-010", "Avenida Afonso Pena", "Centro", "Belo Horizonte", "MG", null),
            "40020000", new Endereco("40020-000", "Rua Chile", "Centro", "Salvador", "BA", null),
            "80010000", new Endereco("80010-000", "Rua XV de Novembro", "Centro", "Curitiba", "PR", null),
            "90010000", new Endereco("90010-000", "Rua dos Andradas", "Centro Histórico", "Porto Alegre", "RS", null));

    public Endereco consultar(String cep) {
        String digitos = normalizar(cep);
        Endereco encontrado = base.get(digitos);
        if (encontrado == null) {
            throw new IllegalArgumentException("CEP não encontrado: " + formatar(digitos));
        }
        return encontrado;
    }

    private static String normalizar(String cep) {
        if (cep == null) {
            throw new IllegalArgumentException("CEP inválido.");
        }
        String digitos = cep.replaceAll("\\D", "");
        if (digitos.length() != 8) {
            throw new IllegalArgumentException("CEP inválido: " + cep);
        }
        return digitos;
    }

    private static String formatar(String digitos) {
        return digitos.substring(0, 5) + "-" + digitos.substring(5);
    }
}
