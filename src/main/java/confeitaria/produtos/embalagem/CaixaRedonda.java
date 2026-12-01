package confeitaria.produtos.embalagem;

import confeitaria.produtos.formato.Tamanho;

import java.math.BigDecimal;

public class CaixaRedonda extends Embalagem {
    private final Tamanho tamanho;

    public CaixaRedonda(Tamanho tamanho) {
        super(
                "EMB_CAIXA_REDONDA_" + tamanho.name(),
                "Caixa Redonda (" + tamanho.getDescricao() + ")",
                new BigDecimal("8.00").multiply(tamanho.getFatorMultiplicador()));
        this.tamanho = tamanho;
    }

    public Tamanho getTamanho() {
        return tamanho;
    }
}