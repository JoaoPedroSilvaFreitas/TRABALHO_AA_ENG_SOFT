package confeitaria.produtos.montagem;

import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.embalagem.CaixaRedonda;
import confeitaria.produtos.embalagem.Embalagem;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.formato.Tamanho;

import java.util.Objects;

public class LinhaTortaFactory implements LinhaConfeitariaFactory {
    private final Tamanho tamanho;

    public LinhaTortaFactory(Tamanho tamanho) {
        this.tamanho = Objects.requireNonNull(tamanho, "Tamanho é obrigatório.");
    }

    @Override
    public ItemEncomenda criarItemPadrao() {
        return new TortaBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.LEITE_NINHO)
                .adicionarRecheio(Recheio.MOUSSE_LIMAO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(tamanho))
                .build();
    }

    @Override
    public Embalagem criarEmbalagem() {
        return new CaixaRedonda(tamanho);
    }
}