package confeitaria.produtos.catalogo;

import confeitaria.produtos.formato.IEspecificacaoFormato;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public abstract class ProdutoConfeitado implements IProdutoConfeitado {
    private final Massa massa;
    private final List<Recheio> recheios;
    private final Cobertura cobertura;
    private final IEspecificacaoFormato formato;
    private final BigDecimal precoBase;

    protected ProdutoConfeitado(
            Massa massa,
            List<Recheio> recheios,
            Cobertura cobertura,
            IEspecificacaoFormato formato,
            BigDecimal precoBase) {
        this.massa = Objects.requireNonNull(massa, "Massa é obrigatória.");
        this.recheios = new ArrayList<>(Objects.requireNonNull(recheios, "Recheios são obrigatórios."));
        this.cobertura = Objects.requireNonNull(cobertura, "Cobertura é obrigatória.");
        this.formato = Objects.requireNonNull(formato, "Formato é obrigatório.");
        this.precoBase = Objects.requireNonNull(precoBase, "Preço base é obrigatório.");
    }

    protected ProdutoConfeitado(ProdutoConfeitado origem) {
        this(origem.massa, origem.recheios, origem.cobertura, origem.formato, origem.precoBase);
    }

    protected abstract String getTipoProduto();

    @Override
    public Massa getMassa() {
        return massa;
    }

    @Override
    public List<Recheio> getRecheios() {
        return Collections.unmodifiableList(recheios);
    }

    @Override
    public Cobertura getCobertura() {
        return cobertura;
    }

    @Override
    public IEspecificacaoFormato getFormato() {
        return formato;
    }

    @Override
    public BigDecimal calcularPreco() {
        return precoBase
                .multiply(formato.calcularFatorPreco())
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        String listaRecheios = recheios.stream()
                .map(Recheio::getDescricao)
                .collect(Collectors.joining(", "));
        return String.format("%s %s %s | %s | Recheios: [%s] | Cobertura: %s",
                getTipoProduto(),
                formato.getNomeFormato(),
                formato.getTamanho().getDescricao(),
                massa.getDescricao(),
                listaRecheios,
                cobertura.getDescricao());
    }
}