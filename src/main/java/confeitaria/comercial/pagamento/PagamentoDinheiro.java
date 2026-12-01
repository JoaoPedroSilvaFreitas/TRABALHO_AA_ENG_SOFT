package confeitaria.comercial.pagamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class PagamentoDinheiro implements IPagamentoStrategy {
    private final BigDecimal valorEntregue;

    public PagamentoDinheiro(BigDecimal valorEntregue) {
        Objects.requireNonNull(valorEntregue, "Valor entregue é obrigatório.");
        if (valorEntregue.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor entregue não pode ser negativo.");
        }
        this.valorEntregue = valorEntregue.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularTroco(BigDecimal valorBase) {
        BigDecimal valorFinal = calcularValorFinal(valorBase);
        if (valorEntregue.compareTo(valorFinal) < 0) {
            throw new IllegalStateException("Valor entregue em dinheiro é menor que o total do pedido.");
        }
        return valorEntregue.subtract(valorFinal).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calcularValorFinal(BigDecimal valorBase) {
        Objects.requireNonNull(valorBase, "Valor base é obrigatório.");
        return valorBase.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        return "Dinheiro (valor informado: R$ " + valorEntregue + ")";
    }
}