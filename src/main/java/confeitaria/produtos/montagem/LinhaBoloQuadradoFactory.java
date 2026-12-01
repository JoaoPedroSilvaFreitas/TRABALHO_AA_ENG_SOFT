package confeitaria.produtos.montagem;

import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.embalagem.CaixaQuadrada;
import confeitaria.produtos.embalagem.Embalagem;
import confeitaria.produtos.formato.FormatoQuadrado;
import confeitaria.produtos.formato.Tamanho;

public class LinhaBoloQuadradoFactory implements LinhaConfeitariaFactory {
    private final Tamanho tamanho;

    public LinhaBoloQuadradoFactory(Tamanho tamanho) {
        if (tamanho == null || tamanho == Tamanho.MINI) {
            throw new IllegalArgumentException("Linha de Bolo Quadrado exige tamanho Pequeno, Médio ou Grande.");
        }
        this.tamanho = tamanho;
    }

    @Override
    public ItemEncomenda criarItemPadrao() {
        return new BoloBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .adicionarRecheio(Recheio.COCO)
                .comCobertura(Cobertura.BRIGADEIRO_CORTE)
                .comFormato(new FormatoQuadrado(tamanho))
                .build();
    }

    @Override
    public Embalagem criarEmbalagem() {
        return new CaixaQuadrada(tamanho);
    }
}