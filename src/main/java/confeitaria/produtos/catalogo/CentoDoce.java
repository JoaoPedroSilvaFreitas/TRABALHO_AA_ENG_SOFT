package confeitaria.produtos.catalogo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CentoDoce implements ItemEncomenda {
    private final int quantidadeCentos;
    private final List<SaborFlyweight> sabores;

    public CentoDoce(int quantidadeCentos, List<SaborFlyweight> sabores) {
        if (quantidadeCentos <= 0) {
            throw new IllegalArgumentException("Quantidade de centos deve ser maior que zero.");
        }
        if (sabores == null || sabores.isEmpty()) {
            throw new IllegalArgumentException("Informe ao menos um sabor de doce.");
        }
        boolean algumInvalido = sabores.stream()
                .anyMatch(s -> s.getCategoria() != SaborFlyweight.Categoria.DOCE);
        if (algumInvalido) {
            throw new IllegalArgumentException("CentoDoce aceita apenas sabores da categoria DOCE.");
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
        return quantidadeCentos + " cento(s) de Doces [" + listaSabores + "]";
    }

    @Override
    public void aceitar(ItemVisitor visitor) {
        visitor.visitarCentoDoce(this);
    }

    @Override
    public CentoDoce clonar() {
        return this;
    }
}