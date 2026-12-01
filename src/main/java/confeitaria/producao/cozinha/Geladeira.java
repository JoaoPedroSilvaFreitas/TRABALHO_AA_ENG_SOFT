package confeitaria.producao.cozinha;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Geladeira extends RecursoCozinha {
    private final int capacidadeMaximaDiaria;
    private final Map<LocalDate, Integer> slotsOcupadosPorData = new HashMap<>();

    public Geladeira(int capacidadeMaximaDiaria) {
        if (capacidadeMaximaDiaria <= 0) {
            throw new IllegalArgumentException("Capacidade da geladeira deve ser positiva.");
        }
        this.capacidadeMaximaDiaria = capacidadeMaximaDiaria;
    }

    public boolean temDisponibilidade(LocalDate data, int slotsNecessarios) {
        Objects.requireNonNull(data, "Data é obrigatória.");
        if (slotsNecessarios < 0) {
            throw new IllegalArgumentException("Slots necessários não podem ser negativos.");
        }
        int ocupados = slotsOcupadosPorData.getOrDefault(data, 0);
        return (ocupados + slotsNecessarios) <= capacidadeMaximaDiaria;
    }

    public void alocar(LocalDate data, int slots) {
        if (slots <= 0) {
            return;
        }
        if (!temDisponibilidade(data, slots)) {
            throw new IllegalStateException("Geladeira sem espaço disponível em " + data + ".");
        }
        int novoTotal = slotsOcupadosPorData.getOrDefault(data, 0) + slots;
        slotsOcupadosPorData.put(data, novoTotal);
        notificarMediador("GELADEIRA_ALOCADA:" + data + ":" + slots);
    }

    public void liberar(LocalDate data, int slots) {
        if (slots <= 0) {
            return;
        }
        int ocupados = slotsOcupadosPorData.getOrDefault(data, 0);
        int novoTotal = Math.max(0, ocupados - slots);
        slotsOcupadosPorData.put(data, novoTotal);
        notificarMediador("GELADEIRA_LIBERADA:" + data + ":" + slots);
    }

    public int getSlotsDisponiveis(LocalDate data) {
        return capacidadeMaximaDiaria - slotsOcupadosPorData.getOrDefault(data, 0);
    }
}