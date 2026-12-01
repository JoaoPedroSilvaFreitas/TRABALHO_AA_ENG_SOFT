package confeitaria.comercial.pagamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class PagamentoCartao implements IPagamentoStrategy {
    private static final BigDecimal TAXA_PARCELAMENTO = new BigDecimal("1.04");
    private final int parcelas;

    public PagamentoCartao(int parcelas) {
        if (parcelas < 1 || parcelas > 6) {
            throw new IllegalArgumentException("Parcelamento no cartão deve ser entre 1 e 6 vezes.");
        }
        this.parcelas = parcelas;
    }

    public int getParcelas() {
        return parcelas;
    }

    @Override
    public BigDecimal calcularValorFinal(BigDecimal valorBase) {
        Objects.requireNonNull(valorBase, "Valor base é obrigatório.");
        BigDecimal valorFinal = (parcelas > 2) ? valorBase.multiply(TAXA_PARCELAMENTO) : valorBase;
        return valorFinal.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        if (parcelas > 2) {
            return "Cartão de Crédito (" + parcelas + "x com acréscimo de 4%)";
        }
        return "Cartão de Crédito (" + parcelas + "x sem juros)";
    }
}
