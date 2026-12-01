package confeitaria.produtos.formato;

import java.math.BigDecimal;

public enum Tamanho {
    MINI("Mini", new BigDecimal("0.70")),
    PEQUENO("Pequena", new BigDecimal("1.00")),
    MEDIO("Média", new BigDecimal("1.45")),
    GRANDE("Grande", new BigDecimal("2.00"));

    private final String descricao;
    private final BigDecimal fatorMultiplicador;

    Tamanho(String descricao, BigDecimal fatorMultiplicador) {
        this.descricao = descricao;
        this.fatorMultiplicador = fatorMultiplicador;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getFatorMultiplicador() {
        return fatorMultiplicador;
    }
}