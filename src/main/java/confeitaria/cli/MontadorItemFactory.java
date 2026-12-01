package confeitaria.cli;

import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoBombom;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Encomenda;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.SaborFlyweight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Factory Method da montagem: escolhe o montador pelo tipo informado e cuida
 * da composição de vários itens em uma {@link Encomenda}.
 */
public class MontadorItemFactory {

    private final Terminal terminal;
    private final CatalogoSaboresFactory catalogo;

    public MontadorItemFactory(Terminal terminal, CatalogoSaboresFactory catalogo) {
        this.terminal = terminal;
        this.catalogo = catalogo;
    }

    public ItemEncomenda montarItemOuEncomenda() {
        ItemEncomenda primeiro = montarUmItem();
        if (!terminal.lerSimNao("Adicionar outro item a esta mesma encomenda? (s/N): ", false)) {
            return primeiro;
        }
        Encomenda encomenda = new Encomenda();
        encomenda.adicionar(primeiro);
        do {
            encomenda.adicionar(montarUmItem());
        } while (terminal.lerSimNao("Adicionar outro item? (s/N): ", false));
        return encomenda;
    }

    private ItemEncomenda montarUmItem() {
        terminal.imprimir();
        int tipo = terminal.lerInteiro(
                "Tipo de item (1 Bolo, 2 Torta, 3 Cento de doces, 4 Cento de bombons): ", 1, 4);
        switch (tipo) {
            case 1:
                return new MontagemBolo(terminal).montar();
            case 2:
                return new MontagemTorta(terminal).montar();
            case 3:
                return montarCentoDoce();
            default:
                return montarCentoBombom();
        }
    }

    private ItemEncomenda montarCentoDoce() {
        int centos = terminal.lerInteiro("Quantidade de centos: ", 1, 999);
        List<SaborFlyweight> sabores = escolherSabores(SaborFlyweight.Categoria.DOCE);
        CentoDoce cento = new CentoDoce(centos, sabores);
        terminal.imprimir("Cento de doces montado: " + terminal.moeda(cento.calcularPreco()));
        return cento;
    }

    private ItemEncomenda montarCentoBombom() {
        int centos = terminal.lerInteiro("Quantidade de centos: ", 1, 999);
        List<SaborFlyweight> sabores = escolherSabores(SaborFlyweight.Categoria.BOMBOM);
        CentoBombom cento = new CentoBombom(centos, sabores);
        terminal.imprimir("Cento de bombons montado: " + terminal.moeda(cento.calcularPreco()));
        return cento;
    }

    private List<SaborFlyweight> escolherSabores(SaborFlyweight.Categoria categoria) {
        List<SaborFlyweight> disponiveis = new ArrayList<>();
        for (SaborFlyweight sabor : catalogo.listarCatalogo().values()) {
            if (sabor.getCategoria() == categoria) {
                disponiveis.add(sabor);
            }
        }
        disponiveis.sort(Comparator.comparing(SaborFlyweight::getNome));

        List<SaborFlyweight> escolhidos = new ArrayList<>();
        while (true) {
            escolhidos.add(terminal.escolherDaLista("Sabor", disponiveis, SaborFlyweight::getNome));
            if (!terminal.lerSimNao("Adicionar outro sabor? (s/N): ", false)) {
                break;
            }
        }
        return escolhidos;
    }
}
