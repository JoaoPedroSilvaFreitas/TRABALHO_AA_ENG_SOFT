package confeitaria.cli;

import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.IProdutoConfeitado;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.formato.IEspecificacaoFormato;
import confeitaria.produtos.montagem.ProdutoConfeitadoBuilder;
import confeitaria.produtos.personalizacao.AcrescimoDecorator;
import confeitaria.produtos.personalizacao.DecoracaoExtraDecorator;
import confeitaria.produtos.personalizacao.TipoAcrescimo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Template Method da montagem de bolos e tortas. A sequência de perguntas é
 * fixa; cada subclasse define formato, limite de recheios e builder.
 */
public abstract class MontagemConfeitado {

    protected final Terminal terminal;

    protected MontagemConfeitado(Terminal terminal) {
        this.terminal = terminal;
    }

    public final ItemEncomenda montar() {
        Massa massa = terminal.escolherDaLista(
                "Massa", Arrays.asList(Massa.values()), Massa::getDescricao);
        IEspecificacaoFormato formato = escolherFormato();
        Cobertura cobertura = escolherCobertura(formato);
        List<Recheio> recheios = escolherRecheios(maximoRecheios());

        IProdutoConfeitado produto = criarBuilder(massa, cobertura, formato, recheios).build();
        terminal.imprimir(getNomeProduto() + " montado(a): "
                + terminal.moeda(produto.calcularPreco()));
        return (ItemEncomenda) aplicarDecoracoes(produto);
    }

    protected abstract String getNomeProduto();

    protected abstract int maximoRecheios();

    protected abstract IEspecificacaoFormato escolherFormato();

    protected abstract ProdutoConfeitadoBuilder criarBuilder(
            Massa massa, Cobertura cobertura,
            IEspecificacaoFormato formato, List<Recheio> recheios);

    private Cobertura escolherCobertura(IEspecificacaoFormato formato) {
        List<Cobertura> coberturas = new ArrayList<>();
        for (Cobertura cobertura : Cobertura.values()) {
            if (formato.suportaCobertura(cobertura)) {
                coberturas.add(cobertura);
            }
        }
        return terminal.escolherDaLista("Cobertura", coberturas, Cobertura::getDescricao);
    }

    private List<Recheio> escolherRecheios(int maximo) {
        List<Recheio> disponiveis = Arrays.asList(Recheio.values());
        List<Recheio> escolhidos = new ArrayList<>();
        while (true) {
            String titulo = "Recheio " + (escolhidos.size() + 1) + " de no máximo " + maximo;
            escolhidos.add(terminal.escolherDaLista(titulo, disponiveis, Recheio::getDescricao));
            if (escolhidos.size() >= maximo) {
                break;
            }
            if (!terminal.lerSimNao("Adicionar outro recheio? (s/N): ", false)) {
                break;
            }
        }
        return escolhidos;
    }

    private IProdutoConfeitado aplicarDecoracoes(IProdutoConfeitado produto) {
        List<TipoAcrescimo> tipos = Arrays.asList(TipoAcrescimo.values());
        while (true) {
            terminal.imprimir();
            terminal.imprimir("Personalização (valor atual: "
                    + terminal.moeda(produto.calcularPreco()) + ")");
            terminal.imprimir("  0 - Concluir sem adicionar");
            for (int i = 0; i < tipos.size(); i++) {
                TipoAcrescimo tipo = tipos.get(i);
                terminal.printf("  %d - %s (+ %s)%n",
                        i + 1, tipo.getDescricao(), terminal.moeda(tipo.getValorAdicional()));
            }
            int opcaoPersonalizada = tipos.size() + 1;
            terminal.printf("  %d - Decoração extra personalizada%n", opcaoPersonalizada);
            int opcao = terminal.lerInteiro("Escolha: ", 0, opcaoPersonalizada);

            if (opcao == 0) {
                break;
            }
            if (opcao <= tipos.size()) {
                produto = new AcrescimoDecorator(produto, tipos.get(opcao - 1));
            } else {
                String descricao = terminal.lerObrigatorio("  Descrição da decoração: ");
                BigDecimal valor = terminal.lerDecimal("  Valor adicional (R$): ", BigDecimal.ZERO);
                produto = new DecoracaoExtraDecorator(produto, descricao, valor);
            }
        }
        return produto;
    }
}
