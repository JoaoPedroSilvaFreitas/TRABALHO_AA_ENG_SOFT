package confeitaria.producao.cozinha;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Observable;
import java.util.Observer;

@SuppressWarnings("deprecation")
public class Confeiteira extends RecursoCozinha implements Observer {
    private final String nome;
    private final boolean admin;
    private final int capacidadeDiariaMinutos;
    private final Map<LocalDate, Integer> minutosAlocadosPorData = new HashMap<>();
    private final List<String> alertasRecebidos = new ArrayList<>();

    public Confeiteira(String nome, boolean admin, int capacidadeDiariaMinutos) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da confeiteira é obrigatório.");
        }
        if (capacidadeDiariaMinutos <= 0) {
            throw new IllegalArgumentException("Capacidade diária em minutos deve ser positiva.");
        }
        this.nome = nome;
        this.admin = admin;
        this.capacidadeDiariaMinutos = capacidadeDiariaMinutos;
    }

    public String getNome() {
        return nome;
    }

    public boolean isAdmin() {
        return admin;
    }

    public boolean temDisponibilidadeAgenda(LocalDate data, int minutosNecessarios) {
        Objects.requireNonNull(data, "Data é obrigatória.");
        if (minutosNecessarios < 0) {
            throw new IllegalArgumentException("Minutos necessários não podem ser negativos.");
        }
        int ocupados = minutosAlocadosPorData.getOrDefault(data, 0);
        return (ocupados + minutosNecessarios) <= capacidadeDiariaMinutos;
    }

    public void reservarAgenda(LocalDate data, int minutos) {
        if (minutos <= 0) {
            return;
        }
        if (!temDisponibilidadeAgenda(data, minutos)) {
            throw new IllegalStateException("Agenda da confeiteira lotada em " + data + ".");
        }
        minutosAlocadosPorData.put(data, minutosAlocadosPorData.getOrDefault(data, 0) + minutos);
        notificarMediador("AGENDA_RESERVADA:" + data + ":" + minutos + "min");
    }

    public void liberarAgenda(LocalDate data, int minutos) {
        if (minutos <= 0) {
            return;
        }
        int ocupados = minutosAlocadosPorData.getOrDefault(data, 0);
        minutosAlocadosPorData.put(data, Math.max(0, ocupados - minutos));
        notificarMediador("AGENDA_LIBERADA:" + data + ":" + minutos + "min");
    }

    public List<String> getAlertasRecebidos() {
        return Collections.unmodifiableList(alertasRecebidos);
    }

    @Override
    public void update(Observable o, Object arg) {
        String mensagem = String.valueOf(arg);
        alertasRecebidos.add(mensagem);
        System.out.println("[Notificação para " + nome + "] " + mensagem);
    }
}