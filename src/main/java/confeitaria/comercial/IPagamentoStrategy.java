package confeitaria.comercial;

import java.math.BigDecimal;

public interface IPagamentoStrategy {
    BigDecimal calcularValorFinal(BigDecimal valorBase);
    String getDescricao();
}