package confeitaria.produtos.catalogo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CentoBombom implements ItemEncomenda {
    private final int quantidadeCentos;
    private final List<SaborFlyweight> sabores;

    public CentoBombom(int quantidadeCentos, List<SaborFlyweight> sabores) {
        if (quantidadeCentos <= 0) {
            throw new IllegalArgumentException("Quantidade de centos deve ser maior que zero.");
        }
        if (sabores == null || sabores.isEmpty()) {
            throw new IllegalArgumentException("Informe ao menos um sabor de bombom.");
        }
        boolean algumInvalido = sabores.stream()
                .anyMatch(s -> s.getCategoria() != SaborFlyweight.Categoria.BOMBOM);
        if (algumInvalido) {
            throw new IllegalArgumentException("CentoBombom aceita apenas sabores da categoria BOMBOM.");
        }
        this.quantidadeCentos = quantidadeCentos;
        this.sabores = new ArrayList<>(sabores);
    }

    public int getQuantidadeCentos() {
        return quantidadeCentos;
    }

    public List<SaborFlyweight> getSabores() {
        return Collections.unmodifiableList(sabores);
    }

    @Override
    public BigDecimal calcularPreco() {
        BigDecimal somaPrecos = sabores.stream()
                .map(SaborFlyweight::getPrecoPorCento)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal mediaCento = somaPrecos.divide(BigDecimal.valueOf(sabores.size()), 2, RoundingMode.HALF_UP);
        return mediaCento.multiply(BigDecimal.valueOf(quantidadeCentos));
    }

    @Override
    public String getDescricao() {
        String listaSabores = sabores.stream()
                .map(SaborFlyweight::getNome)
                .collect(Collectors.joining(", "));
        return quantidadeCentos + " cento(s) de Bombons [" + listaSabores + "]";
    }

    @Override
    public void aceitar(ItemVisitor visitor) {
        visitor.visitarCentoBombom(this);
    }

    @Override
    public CentoBombom clonar() {
        return this;
    }
}