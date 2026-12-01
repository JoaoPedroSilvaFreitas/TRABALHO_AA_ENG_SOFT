package confeitaria.producao.processo;

import java.util.Objects;

import confeitaria.produtos.catalogo.Bolo;

public class ProducaoBolo extends ProcessoProducao {
    private final Bolo bolo;

    public ProducaoBolo(Bolo bolo) {
        this.bolo = Objects.requireNonNull(bolo, "Bolo é obrigatório.");
    }

    @Override
    protected String separarInsumos() {
        return "Separar ingredientes para " + bolo.getMassa().getDescricao()
                + " e " + bolo.getRecheios().size() + " recheio(s).";
    }

    @Override
    protected String prepararBase() {
        return "Bater " + bolo.getMassa().getDescricao() + " e despejar em forma "
                + bolo.getFormato().getNomeFormato() + " " + bolo.getFormato().getTamanho().getDescricao() + ".";
    }

    @Override
    protected String assar() {
        return "Assar bolo a 180°C por 45 minutos e aguardar esfriar completamente.";
    }

    @Override
    protected String montar() {
        return "Prensar camadas com recheios, gelar e finalizar com cobertura de "
                + bolo.getCobertura().getDescricao() + ".";
    }

    @Override
    protected String embalar() {
        return "Acomodar bolo em caixa " + bolo.getFormato().getNomeFormato().toLowerCase()
                + " tamanho " + bolo.getFormato().getTamanho().getDescricao() + ".";
    }
}