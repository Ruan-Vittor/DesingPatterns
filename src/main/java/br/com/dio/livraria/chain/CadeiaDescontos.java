package br.com.dio.livraria.chain;

/** Monta a cadeia padrão: cupom, depois fidelidade, depois o teto. */
public final class CadeiaDescontos {

    private CadeiaDescontos() {
    }

    public static DescontoHandler padrao() {
        DescontoHandler cupom = new DescontoCupom();
        cupom.encadear(new DescontoFidelidade()).encadear(new DescontoTeto());
        return cupom;
    }
}
