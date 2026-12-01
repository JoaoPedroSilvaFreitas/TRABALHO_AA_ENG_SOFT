package confeitaria.produtos.embalagem;

import confeitaria.produtos.formato.Tamanho;

import java.math.BigDecimal;

public class CaixaQuadrada extends Embalagem {
    private final Tamanho tamanho;

    public CaixaQuadrada(Tamanho tamanho) {
        super(
                "EMB_CAIXA_QUADRADA_" + tamanho.name(),
                "Caixa Quadrada (" + tamanho.getDescricao() + ")",
                new BigDecimal("10.00").multiply(tamanho.getFatorMultiplicador()));
        if (tamanho == Tamanho.MINI) {
            throw new IllegalArgumentException("Não existe caixa quadrada para tamanho Mini.");
        }
        this.tamanho = tamanho;
    }

    public Tamanho getTamanho() {
        return tamanho;
    }
}