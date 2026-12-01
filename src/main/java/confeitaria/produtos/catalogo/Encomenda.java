package confeitaria.produtos.catalogo;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Encomenda implements ItemEncomenda {
    private final List<ItemEncomenda> itens = new ArrayList<>();

    public Encomenda() {
    }

    public Encomenda(List<ItemEncomenda> itensIniciais) {
        Objects.requireNonNull(itensIniciais, "Lista de itens não pode ser nula.");
        itensIniciais.forEach(this::adicionar);
    }

    public void adicionar(ItemEncomenda item) {
        Objects.requireNonNull(item, "Item da encomenda não pode ser nulo.");
        if (item == this) {
            throw new IllegalArgumentException("Uma encomenda não pode conter a si mesma.");
        }
        itens.add(item);
    }

    public void remover(ItemEncomenda item) {
        itens.remove(item);
    }

    public List<ItemEncomenda> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public boolean estaVazia() {
        return itens.isEmpty();
    }

    @Override
    public BigDecimal calcularPreco() {
        return itens.stream()
                .map(ItemEncomenda::calcularPreco)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String getDescricao() {
        return itens.stream()
                .map(ItemEncomenda::getDescricao)
                .collect(Collectors.joining("\n- ", "Encomenda:\n- ", ""));
    }

    @Override
    public void aceitar(ItemVisitor visitor) {
        for (ItemEncomenda item : itens) {
            item.aceitar(visitor);
        }
    }

    @Override
    public Encomenda clonar() {
        return new Encomenda(itens);
    }
}