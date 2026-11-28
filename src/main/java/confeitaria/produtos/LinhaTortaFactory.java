package confeitaria.produtos;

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