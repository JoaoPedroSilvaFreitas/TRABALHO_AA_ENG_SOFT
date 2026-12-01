package confeitaria.comercial.pedido;

import confeitaria.comercial.pagamento.IPagamentoStrategy;

import confeitaria.produtos.catalogo.ItemEncomenda;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class PedidoMemento {
    private final ItemEncomenda itemSnapshot;
    private final LocalDate dataEntregaSnapshot;
    private final IPagamentoStrategy pagamentoSnapshot;
    private final LocalDateTime dataRegistro;

    PedidoMemento(ItemEncomenda itemSnapshot, LocalDate dataEntregaSnapshot, IPagamentoStrategy pagamentoSnapshot) {
        this.itemSnapshot = itemSnapshot;
        this.dataEntregaSnapshot = dataEntregaSnapshot;
        this.pagamentoSnapshot = pagamentoSnapshot;
        this.dataRegistro = LocalDateTime.now();
    }

    ItemEncomenda getItemSnapshot() {
        return itemSnapshot;
    }

    LocalDate getDataEntregaSnapshot() {
        return dataEntregaSnapshot;
    }

    IPagamentoStrategy getPagamentoSnapshot() {
        return pagamentoSnapshot;
    }

    public LocalDateTime getDataRegistro() {
        return dataRegistro;
    }
}