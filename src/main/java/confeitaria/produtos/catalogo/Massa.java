package confeitaria.produtos.catalogo;

public enum Massa {
    BRANCA("Massa Branca"),
    CHOCOLATE("Massa de Chocolate");

    private final String descricao;

    Massa(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}