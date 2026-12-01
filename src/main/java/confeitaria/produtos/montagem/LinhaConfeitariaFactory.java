package confeitaria.produtos.montagem;

import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.embalagem.Embalagem;

public interface LinhaConfeitariaFactory {
    ItemEncomenda criarItemPadrao();
    Embalagem criarEmbalagem();
}
