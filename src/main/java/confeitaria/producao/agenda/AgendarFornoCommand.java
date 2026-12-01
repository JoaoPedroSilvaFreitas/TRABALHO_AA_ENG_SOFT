package confeitaria.producao.agenda;

import confeitaria.producao.cozinha.Forno;

import java.time.LocalDate;
import java.util.Objects;

public class AgendarFornoCommand implements IComandoCozinha {
    private final Forno forno;
    private final LocalDate data;
    private final int slots;
    private boolean executado = false;

    public AgendarFornoCommand(Forno forno, LocalDate data, int slots) {
        this.forno = Objects.requireNonNull(forno, "Forno é obrigatório.");
        this.data = Objects.requireNonNull(data, "Data é obrigatória.");
        this.slots = slots;
    }

    @Override
    public void executar() {
        if (executado) {
            return;
        }
        forno.agendar(data, slots);
        executado = true;
    }

    @Override
    public void desfazer() {
        if (!executado) {
            return;
        }
        forno.liberar(data, slots);
        executado = false;
    }

    @Override
    public String getDescricao() {
        return "Agendar " + slots + " slot(s) de forno para " + data;
    }
}