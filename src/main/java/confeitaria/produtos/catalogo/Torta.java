package confeitaria.produtos.catalogo;

import confeitaria.produtos.formato.IEspecificacaoFormato;

import java.math.BigDecimal;
import java.util.List;

public class Torta extends ProdutoConfeitado {
    private static final BigDecimal PRECO_BASE = new BigDecimal("95.00");

    public Torta(Massa massa, List<Recheio> recheios, Cobertura cobertura, IEspecificacaoFormato formato) {
        super(massa, recheios, cobertura, formato, PRECO_BASE);
    }

    private Torta(Torta origem) {
        super(origem);
    }

    @Override
    protected String getTipoProduto() {
        return "Torta";
    }

    @Override
    public IProdutoConfeitado clonar() {
        return new Torta(this);
    }

    @Override
    public void aceitar(ItemVisitor visitor) {
        visitor.visitarTorta(this);
    }
}