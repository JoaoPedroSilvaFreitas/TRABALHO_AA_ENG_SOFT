package confeitaria.produtos.embalagem;

import java.math.BigDecimal;

public class CaixaDoce extends Embalagem {
    private final int capacidadeUnidades;

    public CaixaDoce(int capacidadeUnidades) {
        super(
                "EMB_CAIXA_DOCE_" + capacidadeUnidades,
                "Caixa para " + capacidadeUnidades + " doces/bombons com forminhas",
                new BigDecimal("12.00"));
        if (capacidadeUnidades <= 0) {
            throw new IllegalArgumentException("Capacidade deve ser positiva.");
        }
        this.capacidadeUnidades = capacidadeUnidades;
    }

    public int getCapacidadeUnidades() {
        return capacidadeUnidades;
    }
}