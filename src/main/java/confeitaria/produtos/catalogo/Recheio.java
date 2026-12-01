package confeitaria.produtos.catalogo;

public enum Recheio {
    ABACAXI("Abacaxi"),
    AMENDOIM("Amendoim"),
    BRIGADEIRO("Brigadeiro"),
    BRIGADEIRO_BRANCO("Brigadeiro Branco"),
    BRIGADEIRO_LIMAO_SICILIANO("Brigadeiro de Limão Siciliano"),
    BOMBOM("Bombom"),
    CARAMELO_FLOR_DE_SAL("Caramelo de Flor de Sal"),
    COCO("Coco"),
    CROCANTE_AMENDOIM("Crocante de Amendoim"),
    LEITE_CONDENSADO_COZIDO("Leite Condensado Cozido"),
    LEITE_CONDENSADO_AMEIXA("Leite Condensado Cozido com Ameixa"),
    LEITE_CONDENSADO_COCO("Leite Condensado Cozido com Coco"),
    LEITE_NINHO("Leite Ninho"),
    MOUSSE_CHOCOLATE("Mousse de Chocolate"),
    MOUSSE_CHOCOLATE_BRANCO("Mousse de Chocolate Branco"),
    MOUSSE_LIMAO("Mousse de Limão"),
    MOUSSE_MARACUJA("Mousse de Maracujá"),
    NOZES("Nozes"),
    PACOCA("Paçoca"),
    QUATRO_LEITES("4 Leites");

    private final String descricao;

    Recheio(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}