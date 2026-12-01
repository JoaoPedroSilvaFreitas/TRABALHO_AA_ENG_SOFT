package confeitaria.cli;

import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.formato.FormatoQuadrado;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.formato.IEspecificacaoFormato;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.montagem.ProdutoConfeitadoBuilder;

import java.util.ArrayList;
import java.util.List;

public class MontagemBolo extends MontagemConfeitado {

    private static final int MAXIMO_RECHEIOS = 3;

    public MontagemBolo(Terminal terminal) {
        super(terminal);
    }

    @Override
    protected String getNomeProduto() {
        return "Bolo";
    }

    @Override
    protected int maximoRecheios() {
        return MAXIMO_RECHEIOS;
    }

    @Override
    protected IEspecificacaoFormato escolherFormato() {
        int tipoFormato = terminal.lerInteiro("Formato (1 Redondo, 2 Quadrado): ", 1, 2);
        List<Tamanho> tamanhos = new ArrayList<>();
        for (Tamanho tamanho : Tamanho.values()) {
            if (tamanho != Tamanho.MINI) {
                tamanhos.add(tamanho);
            }
        }
        Tamanho tamanho = terminal.escolherDaLista("Tamanho", tamanhos, Tamanho::getDescricao);
        return (tipoFormato == 1)
                ? new FormatoRedondo(tamanho)
                : new FormatoQuadrado(tamanho);
    }

    @Override
    protected ProdutoConfeitadoBuilder criarBuilder(Massa massa, Cobertura cobertura,
                                                    IEspecificacaoFormato formato,
                                                    List<Recheio> recheios) {
        ProdutoConfeitadoBuilder builder = new BoloBuilder()
                .comMassa(massa)
                .comCobertura(cobertura)
                .comFormato(formato);
        for (Recheio recheio : recheios) {
            builder.adicionarRecheio(recheio);
        }
        return builder;
    }
}
