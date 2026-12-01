package confeitaria.producao.processo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class ProcessoProducao {
    private final List<String> etapasExecutadas = new ArrayList<>();

    public final List<String> executarPreparo() {
        etapasExecutadas.clear();
        registrarEtapa(separarInsumos());
        registrarEtapa(prepararBase());
        if (precisaAssar()) {
            registrarEtapa(assar());
        }
        registrarEtapa(montar());
        registrarEtapa(embalar());
        return Collections.unmodifiableList(etapasExecutadas);
    }

    protected abstract String separarInsumos();
    protected abstract String prepararBase();
    protected abstract String montar();
    protected abstract String embalar();

    protected boolean precisaAssar() {
        return true;
    }

    protected String assar() {
        return "Assar em forno pré-aquecido a 180°C.";
    }

    private void registrarEtapa(String descricao) {
        etapasExecutadas.add(descricao);
    }
}