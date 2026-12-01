package confeitaria.comercial.pedido;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public class HistoricoPedido {
    private final Deque<PedidoMemento> historico = new ArrayDeque<>();

    public void salvar(PedidoMemento memento) {
        Objects.requireNonNull(memento, "Memento não pode ser nulo.");
        historico.push(memento);
    }

    public PedidoMemento desfazer() {
        if (historico.isEmpty()) {
            throw new IllegalStateException("Não há versões anteriores salvas no histórico do pedido.");
        }
        return historico.pop();
    }

    public boolean estaVazio() {
        return historico.isEmpty();
    }

    public int totalVersoes() {
        return historico.size();
    }
}