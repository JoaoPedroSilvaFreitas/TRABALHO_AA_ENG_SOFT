package confeitaria.produtos;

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