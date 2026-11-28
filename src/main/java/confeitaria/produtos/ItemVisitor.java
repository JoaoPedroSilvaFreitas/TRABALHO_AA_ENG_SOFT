package confeitaria.produtos;

public interface ItemVisitor {
    void visitarBolo(Bolo bolo);
    void visitarTorta(Torta torta);
    void visitarCentoDoce(CentoDoce centoDoce);
    void visitarCentoBombom(CentoBombom centoBombom);
    void visitarAcrescimo(AcrescimoDecorator acrescimo);
    void visitarDecoracaoExtra(DecoracaoExtraDecorator decoracao);
}