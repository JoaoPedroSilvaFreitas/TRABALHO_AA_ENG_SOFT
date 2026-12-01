package confeitaria.comercial.pagamento;

import java.math.BigDecimal;

public interface IPagamentoStrategy {
    BigDecimal calcularValorFinal(BigDecimal valorBase);
    String getDescricao();
}