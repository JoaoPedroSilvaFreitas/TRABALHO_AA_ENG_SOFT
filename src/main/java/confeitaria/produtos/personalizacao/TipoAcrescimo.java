package confeitaria.produtos.personalizacao;

import java.math.BigDecimal;

public enum TipoAcrescimo {
    MORANGO("Morango", new BigDecimal("18.00"), "ING_MORANGO", 0.30),
    GELEIA_FRUTAS_VERMELHAS("Geleia de Frutas Vermelhas", new BigDecimal("22.00"), "ING_GELEIA_FRUTAS_VERMELHAS", 0.25),
    GELEIA_MORANGO("Geleia de Morango", new BigDecimal("16.00"), "ING_GELEIA_MORANGO", 0.25),
    NUTELLA("Nutella", new BigDecimal("25.00"), "ING_NUTELLA", 0.25);

    private final String descricao;
    private final BigDecimal valorAdicional;
    private final String codigoInsumo;
    private final double quantidadeInsumo;

    TipoAcrescimo(String descricao, BigDecimal valorAdicional, String codigoInsumo, double quantidadeInsumo) {
        this.descricao = descricao;
        this.valorAdicional = valorAdicional;
        this.codigoInsumo = codigoInsumo;
        this.quantidadeInsumo = quantidadeInsumo;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValorAdicional() {
        return valorAdicional;
    }

    public String getCodigoInsumo() {
        return codigoInsumo;
    }

    public double getQuantidadeInsumo() {
        return quantidadeInsumo;
    }
}
