package confeitaria.producao.agenda;

import confeitaria.producao.cozinha.Geladeira;

import java.time.LocalDate;
import java.util.Objects;

public class AlocarGeladeiraCommand implements IComandoCozinha {
    private final Geladeira geladeira;
    private final LocalDate data;
    private final int slots;
    private boolean executado = false;

    public AlocarGeladeiraCommand(Geladeira geladeira, LocalDate data, int slots) {
        this.geladeira = Objects.requireNonNull(geladeira, "Geladeira é obrigatória.");
        this.data = Objects.requireNonNull(data, "Data é obrigatória.");
        this.slots = slots;
    }

    @Override
    public void executar() {
        if (executado) {
            return;
        }
        geladeira.alocar(data, slots);
        executado = true;
    }

    @Override
    public void desfazer() {
        if (!executado) {
            return;
        }
        geladeira.liberar(data, slots);
        executado = false;
    }

    @Override
    public String getDescricao() {
        return "Alocar " + slots + " slot(s) de geladeira para " + data;
    }
}
