package confeitaria.produtos.catalogo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public enum Cobertura {
    BRIGADEIRO("Brigadeiro", true, false, insumos("ING_LEITE_CONDENSADO", 1.0, "ING_CACAU_PO", 0.2)),
    CHANTILLY("Chantilly", true, false, insumos("ING_CHANTILLY", 1.0)),
    BRIGADEIRO_CORTE("Brigadeiro (sem decoração / para corte)", false, true, insumos("ING_LEITE_CONDENSADO", 1.0, "ING_CACAU_PO", 0.2)),
    CHANTILLY_CORTE("Chantilly (sem decoração / para corte)", false, true, insumos("ING_CHANTILLY", 1.0)),
    CHANTILLY_DECORADO("Chantilly (Decorado)", false, true, insumos("ING_CHANTILLY", 1.0));

    private final String descricao;
    private final boolean permitidaEmRedondo;
    private final boolean permitidaEmQuadrado;
    private final Map<String, Double> insumosPorUnidade;

    Cobertura(String descricao, boolean permitidaEmRedondo, boolean permitidaEmQuadrado, Map<String, Double> insumosPorUnidade) {
        this.descricao = descricao;
        this.permitidaEmRedondo = permitidaEmRedondo;
        this.permitidaEmQuadrado = permitidaEmQuadrado;
        this.insumosPorUnidade = insumosPorUnidade;
    }

    private static Map<String, Double> insumos(Object... codigoQuantidadePares) {
        Map<String, Double> mapa = new LinkedHashMap<>();
        for (int i = 0; i < codigoQuantidadePares.length; i += 2) {
            mapa.put((String) codigoQuantidadePares[i], (Double) codigoQuantidadePares[i + 1]);
        }
        return Collections.unmodifiableMap(mapa);
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isPermitidaEmRedondo() {
        return permitidaEmRedondo;
    }

    public boolean isPermitidaEmQuadrado() {
        return permitidaEmQuadrado;
    }

    public Map<String, Double> getInsumosPorUnidade() {
        return insumosPorUnidade;
    }
}