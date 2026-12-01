package confeitaria.produtos.montagem;

import confeitaria.produtos.catalogo.Torta;

public class TortaBuilder extends ProdutoConfeitadoBuilder {
    private static final int MAX_RECHEIOS = 2;

    @Override
    protected int getMaxRecheios() {
        return MAX_RECHEIOS;
    }

    @Override
    protected void validarRegrasEspecificas() {
        if (!formato.isRedondo()) {
            throw new IllegalStateException("Torta está disponível apenas no formato Redondo.");
        }
    }

    @Override
    protected Torta instanciar() {
        return new Torta(massa, recheios, cobertura, formato);
    }
}