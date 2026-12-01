package confeitaria.produtos.catalogo;

import java.math.BigDecimal;
import java.util.Objects;

public final class SaborFlyweight {
    public enum Categoria {
        DOCE, BOMBOM
    }

    private final String nome;
    private final Categoria categoria;
    private final BigDecimal precoPorCento;

    SaborFlyweight(String nome, Categoria categoria, BigDecimal precoPorCento) {
        this.nome = Objects.requireNonNull(nome);
        this.categoria = Objects.requireNonNull(categoria);
        this.precoPorCento = Objects.requireNonNull(precoPorCento);
    }

    public String getNome() {
        return nome;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public BigDecimal getPrecoPorCento() {
        return precoPorCento;
    }
}