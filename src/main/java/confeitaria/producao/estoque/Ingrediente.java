package confeitaria.producao.estoque;

public class Ingrediente extends Insumo {
    private final boolean perecivel;

    public Ingrediente(String codigo, String nome, String unidadeMedida, double quantidadeMinima, boolean perecivel) {
        super(codigo, nome, unidadeMedida, quantidadeMinima);
        this.perecivel = perecivel;
    }

    public boolean isPerecivel() {
        return perecivel;
    }
}
