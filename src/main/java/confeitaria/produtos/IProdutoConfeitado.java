package confeitaria.produtos;

import java.util.List;

public interface IProdutoConfeitado extends ItemEncomenda {
    Massa getMassa();
    List<Recheio> getRecheios();
    Cobertura getCobertura();
    IEspecificacaoFormato getFormato();
    IProdutoConfeitado clonar();
}