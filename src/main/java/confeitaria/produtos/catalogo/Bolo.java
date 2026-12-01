package confeitaria.produtos.catalogo;

import confeitaria.produtos.formato.IEspecificacaoFormato;

import java.math.BigDecimal;
import java.util.List;

public class Bolo extends ProdutoConfeitado {
    private static final BigDecimal PRECO_BASE = new BigDecimal("120.00");

    public Bolo(Massa massa, List<Recheio> recheios, Cobertura cobertura, IEspecificacaoFormato formato) {
        super(massa, recheios, cobertura, formato, PRECO_BASE);
    }

    private Bolo(Bolo origem) {
        super(origem);
    }

    @Override
    protected String getTipoProduto() {
        return "Bolo";
    }

    @Override
    public IProdutoConfeitado clonar() {
        return new Bolo(this);
    }

    @Override
    public void aceitar(ItemVisitor visitor) {
        visitor.visitarBolo(this);
    }
}