package br.com.dio.livraria.factory;

import br.com.dio.livraria.strategy.EstrategiaFrete;
import br.com.dio.livraria.strategy.FreteEconomico;
import br.com.dio.livraria.strategy.FreteExpresso;
import br.com.dio.livraria.strategy.FreteRetirada;

/** Factory Method das modalidades de frete. */
public final class FreteFactory {

    private FreteFactory() {
    }

    public static EstrategiaFrete criar(TipoFrete tipo) {
        return switch (tipo) {
            case ECONOMICO -> new FreteEconomico();
            case EXPRESSO -> new FreteExpresso();
            case RETIRADA -> new FreteRetirada();
        };
    }
}
