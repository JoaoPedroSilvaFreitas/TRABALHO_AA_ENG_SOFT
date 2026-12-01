package confeitaria.comercial.pagamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class PagamentoPix implements IPagamentoStrategy {
    private static final BigDecimal FATOR_DESCONTO = new BigDecimal("0.95");

    @Override
    public BigDecimal calcularValorFinal(BigDecimal valorBase) {
        Objects.requireNonNull(valorBase, "Valor base é obrigatório.");
        return valorBase.multiply(FATOR_DESCONTO).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        return "Pix (5% de desconto)";
    }
}