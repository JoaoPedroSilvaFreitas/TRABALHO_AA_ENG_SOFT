package confeitaria.produtos.personalizacao;

import confeitaria.produtos.catalogo.IProdutoConfeitado;
import confeitaria.produtos.catalogo.ItemVisitor;


import java.math.BigDecimal;
import java.util.Objects;

public class AcrescimoDecorator extends ProdutoConfeitadoDecorator {
    private final TipoAcrescimo tipoAcrescimo;

    public AcrescimoDecorator(IProdutoConfeitado componente, TipoAcrescimo tipoAcrescimo) {
        super(componente);
        this.tipoAcrescimo = Objects.requireNonNull(tipoAcrescimo, "Tipo de acréscimo é obrigatório.");
    }

    public TipoAcrescimo getTipoAcrescimo() {
        return tipoAcrescimo;
    }

    @Override
    public BigDecimal calcularPreco() {
        return super.calcularPreco().add(tipoAcrescimo.getValorAdicional());
    }

    @Override
    public String getDescricao() {
        return super.getDescricao() + " + Acréscimo: " + tipoAcrescimo.getDescricao();
    }

    @Override
    public IProdutoConfeitado clonar() {
        return new AcrescimoDecorator(componente.clonar(), tipoAcrescimo);
    }

    @Override
    public void aceitar(ItemVisitor visitor) {
        componente.aceitar(visitor);
        visitor.visitarAcrescimo(this);
    }
}


































