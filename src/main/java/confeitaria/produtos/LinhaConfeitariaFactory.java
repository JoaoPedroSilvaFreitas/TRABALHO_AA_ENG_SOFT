package confeitaria.produtos;

public interface LinhaConfeitariaFactory {
    ItemEncomenda criarItemPadrao();
    Embalagem criarEmbalagem();
}
