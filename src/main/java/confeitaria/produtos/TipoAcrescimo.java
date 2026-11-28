package confeitaria.produtos;

import java.math.BigDecimal;

public enum TipoAcrescimo {
    MORANGO("Morango", new BigDecimal("18.00")),
    GELEIA_FRUTAS_VERMELHAS("Geleia de Frutas Vermelhas", new BigDecimal("22.00")),
    GELEIA_MORANGO("Geleia de Morango", new BigDecimal("16.00")),
    NUTELLA("Nutella", new BigDecimal("25.00"));

    private final String descricao;
    private final BigDecimal valorAdicional;

    TipoAcrescimo(String descricao, BigDecimal valorAdicional) {
        this.descricao = descricao;
        this.valorAdicional = valorAdicional;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValorAdicional() {
        return valorAdicional;
    }
}
