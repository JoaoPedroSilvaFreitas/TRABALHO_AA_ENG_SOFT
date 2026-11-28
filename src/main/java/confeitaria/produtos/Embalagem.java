package confeitaria.produtos;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Embalagem {
    private final String codigoInsumo;
    private final String descricao;
    private final BigDecimal custoUnitario;

    protected Embalagem(String codigoInsumo, String descricao, BigDecimal custoUnitario) {
        this.codigoInsumo = Objects.requireNonNull(codigoInsumo);
        this.descricao = Objects.requireNonNull(descricao);
        this.custoUnitario = Objects.requireNonNull(custoUnitario);
    }

    public String getCodigoInsumo() {
        return codigoInsumo;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getCustoUnitario() {
        return custoUnitario;
    }
}