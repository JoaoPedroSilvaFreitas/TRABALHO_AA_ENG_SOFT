package confeitaria.produtos;

public enum Cobertura {
    BRIGADEIRO("Brigadeiro", true, false),
    CHANTILLY("Chantilly", true, false),
    BRIGADEIRO_CORTE("Brigadeiro (sem decoração / para corte)", false, true),
    CHANTILLY_CORTE("Chantilly (sem decoração / para corte)", false, true),
    CHANTILLY_DECORADO("Chantilly (Decorado)", false, true);

    private final String descricao;
    private final boolean permitidaEmRedondo;
    private final boolean permitidaEmQuadrado;

    Cobertura(String descricao, boolean permitidaEmRedondo, boolean permitidaEmQuadrado) {
        this.descricao = descricao;
        this.permitidaEmRedondo = permitidaEmRedondo;
        this.permitidaEmQuadrado = permitidaEmQuadrado;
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
}