package confeitaria.produtos;

import java.util.List;
import java.util.Objects;

public class LinhaDocesFactory implements LinhaConfeitariaFactory {
    private final CatalogoSaboresFactory catalogo;

    public LinhaDocesFactory(CatalogoSaboresFactory catalogo) {
        this.catalogo = Objects.requireNonNull(catalogo, "Catálogo de sabores é obrigatório.");
    }

    @Override
    public ItemEncomenda criarItemPadrao() {
        return new CentoDoce(1, List.of(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro"),
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Beijinho")));
    }

    @Override
    public Embalagem criarEmbalagem() {
        return new CaixaDoce(100);
    }
}
