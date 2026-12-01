package confeitaria.producao.processo;

import java.util.Objects;

import confeitaria.produtos.catalogo.Torta;

public class ProducaoTorta extends ProcessoProducao {
    private final Torta torta;

    public ProducaoTorta(Torta torta) {
        this.torta = Objects.requireNonNull(torta, "Torta é obrigatória.");
    }

    @Override
    protected String separarInsumos() {
        return "Separar insumos para base de torta (" + torta.getMassa().getDescricao() + ") e 2 camadas de recheio.";
    }

    @Override
    protected String prepararBase() {
        return "Preparar massa leve em aro redondo tamanho " + torta.getFormato().getTamanho().getDescricao() + ".";
    }

    @Override
    protected String assar() {
        return "Assar torta a 180°C por 30 minutos.";
    }

    @Override
    protected String montar() {
        return "Rechear torta, aplicar cobertura de " + torta.getCobertura().getDescricao() + " e refrigerar.";
    }

    @Override
    protected String embalar() {
        return "Embalar torta em caixa redonda tamanho " + torta.getFormato().getTamanho().getDescricao() + ".";
    }
}