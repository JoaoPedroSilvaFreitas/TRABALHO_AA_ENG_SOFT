package confeitaria.producao.estoque;

import java.util.Objects;

public abstract class Insumo {
    private final String codigo;
    private final String nome;
    private final String unidadeMedida;
    private final double quantidadeMinima;

    protected Insumo(String codigo, String nome, String unidadeMedida, double quantidadeMinima) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código do insumo é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do insumo é obrigatório.");
        }
        if (unidadeMedida == null || unidadeMedida.isBlank()) {
            throw new IllegalArgumentException("Unidade de medida é obrigatória.");
        }
        if (quantidadeMinima < 0) {
            throw new IllegalArgumentException("Quantidade mínima não pode ser negativa.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nome = nome.trim();
        this.unidadeMedida = unidadeMedida.trim();
        this.quantidadeMinima = quantidadeMinima;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public double getQuantidadeMinima() {
        return quantidadeMinima;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Insumo)) return false;
        Insumo outro = (Insumo) o;
        return codigo.equals(outro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return nome + " [" + codigo + "] (" + unidadeMedida + ")";
    }
}