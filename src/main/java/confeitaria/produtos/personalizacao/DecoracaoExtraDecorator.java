package confeitaria.produtos.personalizacao;

import confeitaria.produtos.catalogo.IProdutoConfeitado;
import confeitaria.produtos.catalogo.ItemVisitor;

import java.math.BigDecimal;
import java.util.Objects;

public class DecoracaoExtraDecorator extends ProdutoConfeitadoDecorator {
    private final String descricaoDecoracao;
    private final BigDecimal valorAdicional;

    public DecoracaoExtraDecorator(IProdutoConfeitado componente, String descricaoDecoracao, BigDecimal valorAdicional) {
        super(componente);
        if (descricaoDecoracao == null || descricaoDecoracao.isBlank()) {
            throw new IllegalArgumentException("Descrição da decoração é obrigatória.");
        }
        Objects.requireNonNull(valorAdicional, "Valor adicional é obrigatório.");
        if (valorAdicional.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor adicional não pode ser negativo.");
        }
        this.descricaoDecoracao = descricaoDecoracao;
        this.valorAdicional = valorAdicional;
    }

    public String getDescricaoDecoracao() {
        return descricaoDecoracao;
    }

    public BigDecimal getValorAdicional() {
        return valorAdicional;
    }

    @Override
    public BigDecimal calcularPreco() {
        return super.calcularPreco().add(valorAdicional);
    }

    @Override
    public String getDescricao() {
        return super.getDescricao() + " + Decoração Extra: " + descricaoDecoracao;
    }

    @Override
    public IProdutoConfeitado clonar() {
        return new DecoracaoExtraDecorator(componente.clonar(), descricaoDecoracao, valorAdicional);
    }

    @Override
    public void aceitar(ItemVisitor visitor) {
        componente.aceitar(visitor);
        visitor.visitarDecoracaoExtra(this);
    }
}