package confeitaria.producao.processo;

import confeitaria.produtos.catalogo.CentoDoce;
import java.util.Objects;

public class ProducaoDoce extends ProcessoProducao {
    private final CentoDoce centoDoce;

    public ProducaoDoce(CentoDoce centoDoce) {
        this.centoDoce = Objects.requireNonNull(centoDoce, "Cento de doce é obrigatório.");
    }

    @Override
    protected boolean precisaAssar() {
        return false;
    }

    @Override
    protected String separarInsumos() {
        return "Separar leite condensado, manteiga e sabores para " + centoDoce.getDescricao() + ".";
    }

    @Override
    protected String prepararBase() {
        return "Cozinhar massas dos doces em fogo baixo até o ponto de enrolar e resfriar.";
    }

    @Override
    protected String montar() {
        return "Bolear " + (centoDoce.getQuantidadeCentos() * 100) + " unidades, passar no confeito e colocar em forminhas.";
    }

    @Override
    protected String embalar() {
        return "Organizar unidades em " + centoDoce.getQuantidadeCentos() + " caixa(s) para doces.";
    }
}