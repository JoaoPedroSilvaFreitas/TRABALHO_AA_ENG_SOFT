package confeitaria.produtos.montagem;

import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.formato.Tamanho;
public class BoloBuilder extends ProdutoConfeitadoBuilder {
    private static final int MAX_RECHEIOS = 3;

    @Override
    protected int getMaxRecheios() {
        return MAX_RECHEIOS;
    }

    @Override
    protected void validarRegrasEspecificas() {
        if (formato.getTamanho() == Tamanho.MINI) {
            throw new IllegalStateException("Bolo não está disponível no tamanho Mini.");
        }
    }

    @Override
    protected Bolo instanciar() {
        return new Bolo(massa, recheios, cobertura, formato);
    }
}