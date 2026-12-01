package confeitaria.produtos.embalagem;
import confeitaria.producao.estoque.Insumo;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Embalagem extends Insumo {
    private static final double QUANTIDADE_MINIMA_PADRAO = 5.0;
    private final BigDecimal custoUnitario;

    protected Embalagem(String codigoInsumo, String descricao, BigDecimal custoUnitario) {
        this(codigoInsumo, descricao, custoUnitario, QUANTIDADE_MINIMA_PADRAO);
    }

    protected Embalagem(String codigoInsumo, String descricao, BigDecimal custoUnitario, double quantidadeMinima) {
        super(codigoInsumo, descricao, "un", quantidadeMinima);
        this.custoUnitario = Objects.requireNonNull(custoUnitario, "Custo unitário é obrigatório.");
    }

    public String getCodigoInsumo() {
        return getCodigo();
    }

    public String getDescricao() {
        return getNome();
    }

    public BigDecimal getCustoUnitario() {
        return custoUnitario;
    }
}