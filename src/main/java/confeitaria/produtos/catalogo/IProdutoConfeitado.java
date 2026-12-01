package confeitaria.produtos.catalogo;

import confeitaria.produtos.formato.IEspecificacaoFormato;

import java.util.List;

public interface IProdutoConfeitado extends ItemEncomenda {
    Massa getMassa();
    List<Recheio> getRecheios();
    Cobertura getCobertura();
    IEspecificacaoFormato getFormato();
    IProdutoConfeitado clonar();
}