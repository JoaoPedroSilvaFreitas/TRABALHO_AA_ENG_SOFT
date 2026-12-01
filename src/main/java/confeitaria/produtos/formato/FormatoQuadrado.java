package confeitaria.produtos.formato;

import confeitaria.produtos.catalogo.Cobertura;

import java.math.BigDecimal;
import java.util.Objects;

public class FormatoQuadrado implements IEspecificacaoFormato {
    private static final BigDecimal ADICIONAL_CORTE_QUADRADO = new BigDecimal("1.10");
    private final Tamanho tamanho;

    public FormatoQuadrado(Tamanho tamanho) {
        Objects.requireNonNull(tamanho, "Tamanho é obrigatório.");
        if (tamanho == Tamanho.MINI) {
            throw new IllegalArgumentException("Formato quadrado não suporta tamanho Mini.");
        }
        this.tamanho = tamanho;
    }

    @Override
    public String getNomeFormato() {
        return "Quadrado";
    }

    @Override
    public Tamanho getTamanho() {
        return tamanho;
    }

    @Override
    public BigDecimal calcularFatorPreco() {
        return tamanho.getFatorMultiplicador().multiply(ADICIONAL_CORTE_QUADRADO);
    }

    @Override
    public boolean suportaCobertura(Cobertura cobertura) {
        return cobertura != null && cobertura.isPermitidaEmQuadrado();
    }

    @Override
    public boolean isRedondo() {
        return false;
    }
}