package confeitaria.producao.agenda;

import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.IEstoque;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class ReservarInsumosCommand implements IComandoCozinha {
    private final IEstoque estoque;
    private final Map<String, Double> insumosParaReservar;
    private final Map<String, Double> insumosEfetivamenteReservados = new LinkedHashMap<>();
    private boolean executado = false;

    public ReservarInsumosCommand(IEstoque estoque, Map<String, Double> insumosParaReservar) {
        this.estoque = Objects.requireNonNull(estoque, "Estoque é obrigatório.");
        this.insumosParaReservar = new LinkedHashMap<>(
                Objects.requireNonNull(insumosParaReservar, "Mapa de insumos é obrigatório."));
    }

    @Override
    public void executar() {
        if (executado) {
            return;
        }
        try {
            for (Map.Entry<String, Double> entry : insumosParaReservar.entrySet()) {
                estoque.reservar(entry.getKey(), entry.getValue());
                insumosEfetivamenteReservados.put(entry.getKey(), entry.getValue());
            }
            executado = true;
        } catch (RuntimeException ex) {
            for (Map.Entry<String, Double> reservado : insumosEfetivamenteReservados.entrySet()) {
                estoque.estornar(reservado.getKey(), reservado.getValue());
            }
            insumosEfetivamenteReservados.clear();
            throw ex;
        }
    }

    @Override
    public void desfazer() {
        if (!executado) {
            return;
        }
        for (Map.Entry<String, Double> reservado : insumosEfetivamenteReservados.entrySet()) {
            estoque.estornar(reservado.getKey(), reservado.getValue());
        }
        insumosEfetivamenteReservados.clear();
        executado = false;
    }

    @Override
    public String getDescricao() {
        return "Reservar " + insumosParaReservar.size() + " tipo(s) de insumo no estoque";
    }
}
