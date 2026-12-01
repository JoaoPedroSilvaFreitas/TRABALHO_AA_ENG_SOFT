package confeitaria.produtos.personalizacao;

import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.IProdutoConfeitado;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.formato.IEspecificacaoFormato;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public abstract class ProdutoConfeitadoDecorator implements IProdutoConfeitado {
    protected final IProdutoConfeitado componente;

    protected ProdutoConfeitadoDecorator(IProdutoConfeitado componente) {
        this.componente = Objects.requireNonNull(componente, "Produto base para decoração é obrigatório.");
    }

    @Override
    public Massa getMassa() {
        return componente.getMassa();
    }

    @Override
    public List<Recheio> getRecheios() {
        return componente.getRecheios();
    }

    @Override
    public Cobertura getCobertura() {
        return componente.getCobertura();
    }

    @Override
    public IEspecificacaoFormato getFormato() {
        return componente.getFormato();
    }

    @Override
    public BigDecimal calcularPreco() {
        return componente.calcularPreco();
    }

    @Override
    public String getDescricao() {
        return componente.getDescricao();
    }
}