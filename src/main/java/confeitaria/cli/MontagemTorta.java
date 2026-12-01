package confeitaria.cli;

import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.formato.IEspecificacaoFormato;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.montagem.ProdutoConfeitadoBuilder;
import confeitaria.produtos.montagem.TortaBuilder;

import java.util.Arrays;
import java.util.List;

public class MontagemTorta extends MontagemConfeitado {

    private static final int MAXIMO_RECHEIOS = 2;

    public MontagemTorta(Terminal terminal) {
        super(terminal);
    }

    @Override
    protected String getNomeProduto() {
        return "Torta";
    }

    @Override
    protected int maximoRecheios() {
        return MAXIMO_RECHEIOS;
    }

    @Override
    protected IEspecificacaoFormato escolherFormato() {
        Tamanho tamanho = terminal.escolherDaLista(
                "Tamanho", Arrays.asList(Tamanho.values()), Tamanho::getDescricao);
        return new FormatoRedondo(tamanho);
    }

    @Override
    protected ProdutoConfeitadoBuilder criarBuilder(Massa massa, Cobertura cobertura,
                                                    IEspecificacaoFormato formato,
                                                    List<Recheio> recheios) {
        ProdutoConfeitadoBuilder builder = new TortaBuilder()
                .comMassa(massa)
                .comCobertura(cobertura)
                .comFormato(formato);
        for (Recheio recheio : recheios) {
            builder.adicionarRecheio(recheio);
        }
        return builder;
    }
}
