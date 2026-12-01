package confeitaria.producao.relatorio;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import confeitaria.produtos.personalizacao.AcrescimoDecorator;
import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.catalogo.CentoBombom;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.personalizacao.DecoracaoExtraDecorator;
import confeitaria.produtos.formato.IEspecificacaoFormato;
import confeitaria.produtos.catalogo.ItemVisitor;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.Torta;

public class CalculoInsumosVisitor implements ItemVisitor {
    private final Map<String, Double> insumosNecessarios = new LinkedHashMap<>();

    @Override
    public void visitarBolo(Bolo bolo) {
        double fator = bolo.getFormato().getTamanho().getFatorMultiplicador().doubleValue();
        acumularMassa(bolo.getMassa(), 0.50 * fator);
        acumularRecheios(bolo.getRecheios(), 0.35 * fator);
        acumularCobertura(bolo.getCobertura(), 0.40 * fator);
        acumularEmbalagemConfeitado(bolo.getFormato());
    }

    @Override
    public void visitarTorta(Torta torta) {
        double fator = torta.getFormato().getTamanho().getFatorMultiplicador().doubleValue();
        acumularMassa(torta.getMassa(), 0.35 * fator);
        acumularRecheios(torta.getRecheios(), 0.30 * fator);
        acumularCobertura(torta.getCobertura(), 0.30 * fator);
        acumularEmbalagemConfeitado(torta.getFormato());
    }

    @Override
    public void visitarCentoDoce(CentoDoce centoDoce) {
        int centos = centoDoce.getQuantidadeCentos();
        adicionar("ING_LEITE_CONDENSADO", 3.0 * centos);
        adicionar("ING_MANTEIGA", 0.15 * centos);
        adicionar("EMB_CAIXA_DOCE_100", centos);
    }

    @Override
    public void visitarCentoBombom(CentoBombom centoBombom) {
        int centos = centoBombom.getQuantidadeCentos();
        adicionar("ING_LEITE_CONDENSADO", 3.0 * centos);
        adicionar("ING_CHOCOLATE_COBERTURA", 1.2 * centos);
        adicionar("EMB_CAIXA_DOCE_100", centos);
    }

    @Override
    public void visitarAcrescimo(AcrescimoDecorator acrescimo) {
        adicionar(acrescimo.getTipoAcrescimo().getCodigoInsumo(), acrescimo.getTipoAcrescimo().getQuantidadeInsumo());
    }

    @Override
    public void visitarDecoracaoExtra(DecoracaoExtraDecorator decoracao) {
        adicionar("ING_CORANTE_CONFEITO", 1.0);
    }

    public Map<String, Double> getInsumosNecessarios() {
        return Collections.unmodifiableMap(insumosNecessarios);
    }

    private void acumularMassa(Massa massa, double pesoBaseKg) {
        adicionar("ING_FARINHA_TRIGO", pesoBaseKg);
        adicionar("ING_ACUCAR", pesoBaseKg * 0.8);
        adicionar("ING_OVOS", Math.ceil(pesoBaseKg * 8));
        if (massa == Massa.CHOCOLATE) {
            adicionar("ING_CACAU_PO", pesoBaseKg * 0.25);
        }
    }

    private void acumularRecheios(List<Recheio> recheios, double pesoPorCamadaKg) {
        for (Recheio recheio : recheios) {
            adicionar("ING_LEITE_CONDENSADO", pesoPorCamadaKg);
            adicionar("ING_RECHEIO_" + recheio.name(), pesoPorCamadaKg * 0.5);
        }
    }

    private void acumularCobertura(Cobertura cobertura, double quantidade) {
        cobertura.getInsumosPorUnidade().forEach((codigoInsumo, porUnidade) -> adicionar(codigoInsumo, porUnidade * quantidade));
    }

    private void acumularEmbalagemConfeitado(IEspecificacaoFormato formato) {
        String prefixo = formato.isRedondo() ? "EMB_CAIXA_REDONDA_" : "EMB_CAIXA_QUADRADA_";
        adicionar(prefixo + formato.getTamanho().name(), 1.0);
    }

    private void adicionar(String codigoInsumo, double quantidade) {
        insumosNecessarios.merge(codigoInsumo, quantidade, Double::sum);
    }
}